package com.example.mall.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author zszha
 * @version 1.0
 * @date 2026/6/8 08:31
 */
@SpringBootApplication(scanBasePackages = "com.example.mall")
@MapperScan("com.example.mall.user.mapper")
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
