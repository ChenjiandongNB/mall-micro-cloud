package com.example.mall.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// SpringBoot 核心注解：标记这是一个 SpringBoot 应用
// scanBasePackages = "com.example.mall"：全局扫描 com. example.mall 包及其子包下的所有 Bean
@SpringBootApplication(scanBasePackages = "com.example.mall")
// 扫描指定包下所有 Mapper 接口，自动创建代理对象并注入 Spring 容器
@MapperScan("com.example.mall.product.mapper")
public class ProductServiceApplication {
    /**
     * main 方法：Java 程序的入口
     * 作用：启动 SpringBoot 应用，初始化容器、加载配置、创建 Bean、启动 Web 服务等
     */
    public static void main(String[] args) {
        // 启动 SpringBoot 应用
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}