//package com.example.mall.user.config;
//
//import io.swagger.v3.oas.models.Components;
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Contact;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.security.SecurityRequirement;
//import io.swagger.v3.oas.models.security.SecurityScheme;
//import org.springdoc.core.models.GroupedOpenApi;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpHeaders;
//
//@Configuration
//public class Knife4jConfig {
//    private static final String SECURITY_SCHEME_NAME = HttpHeaders.AUTHORIZATION;
//    // 文档基础信息+全局鉴权
//    @Bean
//    public OpenAPI openAPI() {
//
//
//        return new OpenAPI()
//                .info(new Info()
//                        .title("用户服务接口文档")
//                        .version("V1.0.0")
//                        .description("用户模块：用户信息、登录日志、收货地址接口")
//                        .contact(new Contact().name("后端开发组").email("dev@xxx.com"))
//                )
//                // 全局应用鉴权：所有接口都启用 Authorization 鉴权
//                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
//                // 定义组件：声明 Header 类型的鉴权规则
//                .components(new Components()
//                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
//                                new SecurityScheme()
//                                        .name(SECURITY_SCHEME_NAME)
//                                        // 鉴权类型：apiKey（请求头形式）
//                                        .type(SecurityScheme.Type.APIKEY)
//                                        // 位置：header 请求头
//                                        .in(SecurityScheme.In.HEADER)
//                                        .description("请输入登录接口返回的 Token 字符串")));
//    }
//
//    // 分组、指定扫描包（如果没有分组，此配置可以不要）
//    @Bean
//    public GroupedOpenApi productGroup() {
//        return GroupedOpenApi.builder()
//                .group("api")
//                .displayName("用户模块")
//                .packagesToScan("com.example.mall.user.controller")
//                .build();
//    }
//}