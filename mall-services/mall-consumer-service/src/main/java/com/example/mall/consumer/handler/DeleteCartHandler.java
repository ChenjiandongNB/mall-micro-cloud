package com.example.mall.consumer.handler;

import com.alibaba.fastjson2.JSON;
import com.example.mall.api.cart.CartFeignClient;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.MqHeaderUtil;
import com.example.mall.common.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Component
public class DeleteCartHandler {
    @Autowired
    private CartFeignClient cartFeignClient;
    @Autowired
    private MqHeaderUtil mqHeaderUtil;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Bean
    public Consumer<Message<String>> deleteCartInput() {
        return message -> {
            // 1. 获取消息
            // 1.1 获取RocketMQ事务ID，用于幂等判断
            String key = (String) message.getHeaders().get("TRANSACTION_ID");
            String lockKey = "que:lock:" + key;
            //  获取消息体
            String bodyStr = message.getPayload();
            //List<String> cartIdList = JSON.parseArray(bodyStr, String.class);
            List<String> cartIdList;
            if(bodyStr.startsWith("[")){
                cartIdList = JSON.parseArray(bodyStr, String.class);
            }else {
                cartIdList = Collections.singletonList(bodyStr);
            }
            // 2. 幂等校验
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 30, TimeUnit.SECONDS);
            if(!Boolean.TRUE.equals(acquired)){
               return;
            }
            // 3. 删除购物车           
            try {
                
                // 3.1 恢复Web请求上下文，解决Feign RequestAttributes null
                String headerJson = (String) message.getHeaders().get("MQ_HTTP_HEADER");
                Map<String, Object> headerMap = JSON.parseObject(headerJson);
                mqHeaderUtil.buildMockRequestContext(headerMap);
                // 3.2 远程调用删除购物车（
                Result result = cartFeignClient.removeCart(cartIdList);
                if (!ResultCodeEnum.SUCCESS.getCode().equals(result.getCode())) {
                    System.out.println("删除购物车失败");
                    throw new BusinessException(result.getCode(), result.getMsg());
                }
                System.out.println("删除购物车");
            } catch (Exception e) {
                // 抛出异常触发Stream自动重试，达到max-attempts进入死信
                throw new RuntimeException("消费删除购物车消息异常", e);
            } finally {
                // 必须清理ThreadLocal，线程池复用防串上下文
                mqHeaderUtil.clearContext();
            }
        };
    }
}