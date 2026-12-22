package com.example.mall.filter;

import com.example.mall.common.config.RedisConfig;
import com.example.mall.common.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;

class AuthGatewayFilterFactoryTest {
    private final JwtUtil jwt = new JwtUtil();
    private final RedisConnection connection = mock(RedisConnection.class);
    private final AtomicReference<String> stored = new AtomicReference<>();
    private GatewayFilter filter;
    private String oldToken;

    @BeforeEach
    void setUp() {
        // 使用项目实际的序列化器，只模拟 Redis 连接，不访问开发环境。
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        when(factory.getConnection()).thenReturn(connection);
        when(connection.keyCommands()).thenReturn(connection);
        when(connection.get(any(byte[].class))).thenAnswer(i -> {
            String value = stored.get();
            return value == null ? null : value.getBytes(UTF_8);
        });
        when(connection.<Long>evalSha(anyString(), eq(ReturnType.INTEGER), eq(1), any(byte[][].class)))
                .thenAnswer(invocation -> {
                    byte[][] args = (byte[][]) invocation.getRawArguments()[3];
                    assertEquals("user:token:1001", new String(args[0], UTF_8));
                    assertEquals("60000", new String(args[3], UTF_8));
                    String current = stored.get();
                    return new String(args[1], UTF_8).equals(current)
                            && stored.compareAndSet(current, new String(args[2], UTF_8)) ? 1L : 0L;
                });

        ReflectionTestUtils.setField(jwt, "redisTemplate", new RedisConfig().redisTemplate(factory));
        ReflectionTestUtils.setField(jwt, "secretKey", UUID.randomUUID().toString());
        ReflectionTestUtils.setField(jwt, "expireTime", 60_000L);
        ReflectionTestUtils.setField(jwt, "tokenPrefix", "user:token");
        ReflectionTestUtils.setField(jwt, "blacklistPrefix", "blacklist:token");
        oldToken = jwt.createToken(1001L);
        stored.set("\"" + oldToken + "\"");

        AuthGatewayFilterFactory auth = new AuthGatewayFilterFactory();
        ReflectionTestUtils.setField(auth, "jwtUtil", jwt);
        filter = auth.apply(new AuthGatewayFilterFactory.Config().setPatterns(List.of("/api/user/login")));
    }

    private MockServerWebExchange request() {
        return MockServerWebExchange.from(MockServerHttpRequest.get("/api/order/list")
                .header(AUTHORIZATION, oldToken));
    }

    @Test
    void onlyOneOfThreeValidatedRequestsReturnsTheStoredToken() {
        var requests = List.of(request(), request(), request());
        // 先让三个请求都完成鉴权，再让它们并发提交响应。
        var responses = requests.stream().map(exchange -> filter.filter(exchange, downstream -> {
            assertEquals("1001", downstream.getRequest().getHeaders().getFirst("X-User-Id"));
            downstream.getResponse().getHeaders().set(AUTHORIZATION, "stale");
            return Mono.defer(() -> downstream.getResponse().setComplete());
        })).toList();
        assertEquals(oldToken, jwt.getStoredToken(1001L));
        Mono.when(responses).block(Duration.ofSeconds(10));

        var headers = requests.stream()
                .flatMap(exchange -> exchange.getResponse().getHeaders().getOrEmpty(AUTHORIZATION).stream())
                .toList();
        assertEquals(1, headers.size());
        String winner = headers.get(0);
        assertNotEquals(oldToken, winner);
        assertNotEquals(jwt.parseToken(oldToken).getId(), jwt.parseToken(winner).getId());
        assertEquals(winner, jwt.getStoredToken(1001L));
        assertTrue(jwt.validateTokenWithRedis(winner));
    }

    @Test
    void logoutDuringRequestCannotReviveSession() {
        var exchange = request();
        filter.filter(exchange, downstream -> {
            stored.set(null);
            return downstream.getResponse().setComplete();
        }).block(Duration.ofSeconds(10));
        assertNull(stored.get());
        assertFalse(exchange.getResponse().getHeaders().containsKey(AUTHORIZATION));
    }

    @Test
    void delayedResponseCannotReplaceANewerLogin() {
        var exchange = request();
        String loginToken = jwt.createToken(1001L);
        filter.filter(exchange, downstream -> {
            stored.set("\"" + loginToken + "\"");
            return downstream.getResponse().setComplete();
        }).block(Duration.ofSeconds(10));
        assertEquals(loginToken, jwt.getStoredToken(1001L));
        assertFalse(exchange.getResponse().getHeaders().containsKey(AUTHORIZATION));
    }

    @Test
    void redisFailureDoesNotPublishAnUnconfirmedTokenOrLoseTheBody() {
        doThrow(new RedisConnectionFailureException("模拟连接中断"))
                .when(connection).evalSha(anyString(), eq(ReturnType.INTEGER), eq(1), any(byte[][].class));
        var exchange = request();
        filter.filter(exchange, downstream -> {
            var response = downstream.getResponse();
            return response.writeWith(Mono.just(response.bufferFactory().wrap("ok".getBytes(UTF_8))));
        }).block(Duration.ofSeconds(10));
        assertEquals("ok", exchange.getResponse().getBodyAsString().block(Duration.ofSeconds(10)));
        assertFalse(exchange.getResponse().getHeaders().containsKey(AUTHORIZATION));
        assertEquals(oldToken, jwt.getStoredToken(1001L));
    }

    @Test
    void failedBusinessRequestDoesNotRotateToken() {
        var exchange = request();
        filter.filter(exchange, downstream -> {
            downstream.getResponse().setStatusCode(HttpStatus.BAD_GATEWAY);
            return downstream.getResponse().setComplete();
        }).block(Duration.ofSeconds(10));
        assertEquals(oldToken, jwt.getStoredToken(1001L));
        assertFalse(exchange.getResponse().getHeaders().containsKey(AUTHORIZATION));
    }

    @Test
    void loginKeepsItsOwnAuthorizationHeader() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/user/login"));
        filter.filter(exchange, downstream -> {
            downstream.getResponse().getHeaders().set(AUTHORIZATION, "login-token");
            return downstream.getResponse().setComplete();
        }).block(Duration.ofSeconds(10));
        assertEquals("login-token", exchange.getResponse().getHeaders().getFirst(AUTHORIZATION));
    }
}
