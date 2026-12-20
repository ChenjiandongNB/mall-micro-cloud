package com.example.mall.aisearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication(
        scanBasePackages = "com.example.mall",
        exclude = DataSourceAutoConfiguration.class
)
public class AiSearchServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiSearchServiceApplication.class, args);
    }
}
