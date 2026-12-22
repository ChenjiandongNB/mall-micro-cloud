package com.example.mall.filter;

import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JwtUtil;
import com.example.mall.common.vo.Result;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class AuthGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthGatewayFilterFactory.Config> {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private JwtUtil jwtUtil;

    public AuthGatewayFilterFactory() {
        super(Config.class);
    }

    /**
     * 短格式参数顺序：patterns 在前，matchTrailingSlash 在后
     * 配置示例：Auth=/login,/user/register,true
     * matchTrailingSlash: true-匹配时忽略末尾斜杠
     */
    @Override
    public List<String> shortcutFieldOrder() {
        return Arrays.asList("patterns", "matchTrailingSlash");
    }

    /**
     * 短格式类型：列表参数 + 尾部布尔标记
     */
    @Override
    public ShortcutType shortcutType() {
        return ShortcutType.GATHER_LIST_TAIL_FLAG;
    }

    /**
     * 创建并返回一个 GatewayFilter 实例，该实例包含认证过滤器的核心处理逻辑。
     * <p>
     * 该过滤器用于对请求进行统一的身份认证和授权校验，主要功能包括：
     * <ul>
     *     <li>白名单放行：对配置的公开路径（如登录、注册、文档等）直接放行，不进行 Token 校验</li>
     *     <li>Token 校验：从请求头中提取 Authorization Token，校验其有效性（是否为空、是否过期）</li>
     *     <li>用户信息提取：解析 Token 中的用户 ID 等信息，存入请求头传递给下游微服务</li>
     *     <li>Token 刷新：仅在 Redis 原子更新成功后将新 Token 放入响应头</li>
     * </ul>
     *
     * @param config 过滤器配置对象(自定义），包含白名单路径列表（patterns）和末尾斜杠匹配策略（matchTrailingSlash）
     * @return GatewayFilter 实例，由 Spring Cloud Gateway 过滤器链执行
     */
    @Override
    public GatewayFilter apply(Config config) {
        return new GatewayFilter() {
            /**
             * 过滤器的核心处理方法，对每个经过网关的请求执行认证逻辑。
             *
             * @param exchange 网关上下文对象，包含请求（ServerHttpRequest）、响应（ServerHttpResponse）及会话信息
             * @param chain    过滤器链，用于将请求传递给下一个过滤器或目标服务
             * @return Mono&lt;Void&gt; 响应式编程的返回结果，表示异步处理完成
             */
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                // 获取请求和响应对象
                ServerHttpRequest request = exchange.getRequest();
                ServerHttpResponse response = exchange.getResponse();
                // 获取当前请求的路径
                String path = request.getURI().getPath();

                // ========== 加日志 ==========
                System.out.println("========== Auth拦截器 ==========");
                System.out.println("请求路径: " + path);
                System.out.println("白名单配置: " + config.getPatterns());

                //1. 放行
                // 1.1 白名单放行
                // 遍历配置的白名单路径，使用 AntPathMatcher 进行通配符匹配（支持 /**、/* 等模式）
                // 如果当前请求路径匹配任一白名单模式，则直接放行，不进行 Token 校验
                for (String pattern : config.getPatterns()) {
                    if (PATH_MATCHER.match(pattern, path)) {
                        return chain.filter(exchange);
                    }
                }
                // 1.2 放行接口文档
                if (path.contains("/v3/api-docs")
                        || path.contains("/swagger-ui")
                        || path.contains("/doc.html")) {
                    return chain.filter(exchange);
                }

                System.out.println("❌ 没有匹配，进入Token校验");
                // 2. Token 校验
// 从请求头中获取 Authorization 头
                String token = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                try {
                    jwtUtil.validateTokenWithRedis(token);
                }catch (BusinessException e){
                    return writeErrorResponse(response, e.getCode(), e.getMessage());
                }



                // 3. 解析 Token，提取用户信息
                try {
                    // 3.1 从 Token 中解析用户信息
                    Claims claims = jwtUtil.parseToken(token);
                    String userId = claims.getSubject();

                    // 3.2 将用户 ID 传给下游服务
                    ServerHttpRequest newRequest = request.mutate()
                            .header("X-User-Id", userId)
                            .header("X-Gateway-Secret", "mall-micro-8080")
                            .build();

                    // 3.3 在响应头提交之前续期，避免业务处理期间提前替换旧 Token。
                    response.beforeCommit(() -> renewToken(response, token, claims));
                    return chain.filter(exchange.mutate().request(newRequest).build());
                } catch (Exception e) {
                    // Token 解析失败（格式错误、签名无效等），视为 Token 无效，返回过期错误
//                    return writeErrorResponse(response, ResultCodeEnum.TOKEN_EXPIRED);
                    return writeErrorResponse(response, ResultCodeEnum.TOKEN_EXPIRED.getCode(), ResultCodeEnum.TOKEN_EXPIRED.getMsg());
                }
            }

            /**
             * 将错误响应写入 HTTP 响应体。
             * <p>
             * 该方法将错误枚举对象序列化为 JSON 格式的字节数组，设置响应头 Content-Type 为 application/json，
             * 并写入响应流，返回给客户端。
             *
             * @param response  网关响应对象，用于设置响应状态、响应头和响应体

             * @return Mono&lt;Void&gt; 表示响应写入完成
             */
//            private Mono<Void> writeErrorResponse(ServerHttpResponse response, ResultCodeEnum errorEnum) {
//                // 设置响应内容类型为 JSON
//                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
//                try {
//                    // 将错误响应对象序列化为 JSON 字节数组
//                    byte[] bytes = objectMapper.writeValueAsBytes(Result.fail(errorEnum));
//                    // 将字节数组包装为 DataBuffer 并写入响应体
//                    return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
//                } catch (JsonProcessingException e) {
//                    // 序列化失败时，返回一个错误流
//                    return response.writeWith(Mono.error(new IOException("响应序列化失败", e)));
//                }
//            }
            private Mono<Void> writeErrorResponse(ServerHttpResponse response, int code, String message) {
                // 设置响应内容类型为 JSON
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                try {
                    // 将错误响应对象序列化为 JSON 字节数组
                    byte[] bytes = objectMapper.writeValueAsBytes(Result.fail(code, message));
                    // 将字节数组包装为 DataBuffer 并写入响应体
                    return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
                } catch (JsonProcessingException e) {
                    // 序列化失败时，返回一个错误流
                    return response.writeWith(Mono.error(new IOException("响应序列化失败", e)));
                }
            }
        };
    }

    private Mono<Void> renewToken(ServerHttpResponse response, String oldToken, Claims claims) {
        // 受保护的接口只有续期成功才返回凭证，不能透传下游的旧值。
        response.getHeaders().remove(HttpHeaders.AUTHORIZATION);
        HttpStatusCode status = response.getStatusCode();
        if (status != null && !status.is2xxSuccessful()) {
            return Mono.empty();
        }

        return Mono.fromCallable(() -> jwtUtil.renewTokenIfCurrent(oldToken, claims))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(result -> result.ifPresent(token ->
                        response.getHeaders().set(HttpHeaders.AUTHORIZATION, token)))
                .onErrorResume(e -> {
                    // 续期失败不应改变已经完成的业务结果，也不下发未确认的 Token。
                    log.warn("Token 续期失败，跳过本次续期：{}", e.getClass().getSimpleName());
                    return Mono.empty();
                })
                .then();
    }

    /**
     * 配置类
     */
    public static class Config {
        private List<String> patterns = new ArrayList<>();
        private boolean matchTrailingSlash = true;

        public List<String> getPatterns() {
            return patterns;
        }

        public Config setPatterns(List<String> patterns) {
            this.patterns = patterns;
            return this;
        }

        public boolean isMatchTrailingSlash() {
            return matchTrailingSlash;
        }

        public Config setMatchTrailingSlash(boolean matchTrailingSlash) {
            this.matchTrailingSlash = matchTrailingSlash;
            return this;
        }
    }
}
