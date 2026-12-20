package com.example.mall.consumer.handler;

import com.alibaba.fastjson2.JSON;
import com.example.mall.api.order.OrderFeignClient;
import com.example.mall.api.order.OrderInfoFeignClient;
import com.example.mall.api.pay.AlipayFeignClient;
import com.example.mall.api.pay.dto.OrderInfoUpdateDTO;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.MqHeaderUtil;
import com.example.mall.common.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Component
public class OrderPaymentCallbackVerifyHandler {
    @Autowired
    private OrderInfoFeignClient orderInfoFeignClient;
    @Autowired
    private OrderFeignClient orderFeignClient;
    @Autowired
    private AlipayFeignClient alipayFeignClient;
    @Autowired
    private MqHeaderUtil mqHeaderUtil;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Bean
    public Consumer<Message<String>> orderCheckInput() {
        return message -> {
            System.out.println("进入消息回查");
            // 1. 获取消息
            // 1.1 获取RocketMQ事务ID，用于幂等判断
            System.out.println("========== 消息头全部信息 ==========");
            message.getHeaders().forEach((k, v) -> System.out.println(k + " = " + v));
            String key = (String) message.getHeaders().get("TRANSACTION_ID");
            System.out.println("========== TRANSACTION_ID: " + key + " ==========");
            String lockKey = "que:lock:" + key;
            System.out.println("========== lockKey: " + lockKey + " ==========");
            // 1.2 获取消息体
            String orderId = message.getPayload();
            // 2. 幂等校验
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 30, TimeUnit.SECONDS);
            System.out.println("========== acquired 的值是：" + acquired + " ==========");
            if(!Boolean.TRUE.equals(acquired)){
                System.out.println("幂等校验失败直接返回");
               return;
            }
            // 3. 查询订单状态
            try {
                // 3.1 恢复Web请求上下文，解决Feign RequestAttributes null
                String headerJson = (String) message.getHeaders().get("MQ_HTTP_HEADER");
                Map<String, Object> headerMap = JSON.parseObject(headerJson);
                mqHeaderUtil.buildMockRequestContext(headerMap);
                // 3.2 远程调用查询订单状态
                Result result = orderInfoFeignClient.getOrderStatus(orderId);
                if (!ResultCodeEnum.SUCCESS.getCode().equals(result.getCode())) {
                    throw new BusinessException(result.getCode(), result.getMsg());
                }
                // 3.3 判断订单状态
                Integer orderStatus = (Integer) result.getData();
                if (orderStatus > 0) {
                    return;
                }
                // 3.4 发起支付回查
                Result paymentResult = alipayFeignClient.queryPaymentResult(orderId);
                if (!ResultCodeEnum.SUCCESS.getCode().equals(paymentResult.getCode())) {
                    System.out.println("回查失败");
                    throw new BusinessException(paymentResult.getCode(), paymentResult.getMsg());
                }
                // 3.5 回查成功修改订单状态，否则删除订单
                if("TRADE_SUCCESS".equals(paymentResult.getData())){
                    OrderInfoUpdateDTO updateDTO = new OrderInfoUpdateDTO();
                    updateDTO.setOrderId(orderId);
                    updateDTO.setStatus(1);
                    updateDTO.setPayType(1);
                    updateDTO.setPaymentTime(LocalDateTime.now());
                    orderInfoFeignClient.update(updateDTO);
                    System.out.println("回查成功");
                }else {
                    // 【修改】去掉 Long.parseLong，直接传String类型的orderId，与Feign接口保持一致
                    // 订单服务内部会先回滚库存再删除订单
                    orderFeignClient.removeById(orderId);
                    System.out.println("删除订单（同时回滚库存）");
                }

            } catch (Exception e) {
                // 抛出异常触发Stream自动重试，达到max-attempts进入死信
                throw new RuntimeException("消费查询订单消息异常", e);
            } finally {
                // 必须清理ThreadLocal，线程池复用防串上下文
                mqHeaderUtil.clearContext();
            }
        };
    }
}