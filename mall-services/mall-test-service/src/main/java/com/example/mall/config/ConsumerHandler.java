package com.example.mall.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Configuration
public class ConsumerHandler {
    @Bean
    public Consumer<Message<String>> testInput() {
        return message -> {
            String payload = message.getPayload();
            Map<String, Object> headers = message.getHeaders();
            System.out.println("收到消息: " + payload + ", 头信息: " + headers);
        };
    }

    @Bean
    public Consumer<Message<String>> testMultipleInputOne() {
        return message -> {
            String payload = message.getPayload();
            Map<String, Object> headers = message.getHeaders();
            System.out.println("消费者1收到消息: " + payload + ", 队列编号: " +headers.get("ROCKET_MQ_QUEUE_ID"));
        };
    }
    @Bean
    public Consumer<Message<String>> testMultipleInputTwo() {
        return message -> {
            String payload = message.getPayload();
            Map<String, Object> headers = message.getHeaders();
            System.out.println("消费者2收到消息: " + payload + ", 队列编号: " +headers.get("ROCKET_MQ_QUEUE_ID"));
        };
    }
    @Bean
    public Consumer<Message<String>> testMultipleInputThree() {
        return message -> {
            String payload = message.getPayload();
            Map<String, Object> headers = message.getHeaders();
            System.out.println("消费者3收到消息: " + payload + ", 队列编号: " +headers.get("ROCKET_MQ_QUEUE_ID"));
        };
    }
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Bean
    public Consumer<Message<String>> testOrderInput() {
        return message -> {
            String payload = message.getPayload();
            Map<String, Object> headers = message.getHeaders();
            String key = (String) headers.get("KES");
            String lockKey = "que:lock:" + key;
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, "1", 20, TimeUnit.SECONDS);
            if(Boolean.TRUE.equals(acquired)){
                System.out.println("订单创建成功:" + payload);
            }else {
                System.out.println("订单创建失败:" + payload + "已重复创建");
            }
        };
    }
}
