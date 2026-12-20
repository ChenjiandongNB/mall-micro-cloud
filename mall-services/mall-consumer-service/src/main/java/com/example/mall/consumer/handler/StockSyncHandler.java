package com.example.mall.consumer.handler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.example.mall.api.seckill.SeckilProductFeignClient;
import com.example.mall.api.seckill.dto.StockDeductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 库存同步消费者
 * 功能：接收 MQ 消息，扣减数据库库存
 * 注意：使用 Redis 幂等校验，防止重复消费
 */
@Component
public class StockSyncHandler {

    @Autowired
    private SeckilProductFeignClient seckillFeignClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Bean
    public Consumer<Message<String>> stockSyncInput() {
        return message -> {
            String body = message.getPayload();
            System.out.println("收到库存同步消息: " + body);

            // ========== 幂等校验：防止重复消费 ==========
            String msgKey = "stock:sync:" + body;
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(msgKey, "1", 60, TimeUnit.SECONDS);

            // 如果 key 已存在，说明这条消息已经处理过，直接跳过
            if (!Boolean.TRUE.equals(isNew)) {
                System.out.println("消息已处理过，跳过（幂等校验）: " + body);
                return;
            }
            // ==========================================

            // 解析消息
            Map<String, Object> msg = JSON.parseObject(body, new TypeReference<Map<String, Object>>() {});

            // 调用秒杀服务更新数据库
            StockDeductDTO dto = new StockDeductDTO();
            dto.setActivityId((Integer) msg.get("activityId"));
            dto.setSkuId(Long.valueOf(msg.get("skuId").toString()));
            dto.setQuantity((Integer) msg.get("quantity"));

            seckillFeignClient.syncStockToDb(dto);
            System.out.println("库存同步成功");
        };
    }
}
