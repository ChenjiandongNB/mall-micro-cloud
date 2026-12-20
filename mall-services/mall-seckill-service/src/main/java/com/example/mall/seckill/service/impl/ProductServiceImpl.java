package com.example.mall.seckill.service.impl;

import com.alibaba.fastjson2.JSON;
import com.example.mall.api.seckill.dto.SeckillActivityDTO;
import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.api.seckill.dto.StockDeductDTO;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.filter.CacheBloomFilter;
import com.example.mall.seckill.service.IPageService;
import com.example.mall.seckill.service.IProductService;
import com.example.mall.seckill.service.ISeckillActivityService;
import com.example.mall.seckill.service.ISeckillGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
@Slf4j
@Service
public class ProductServiceImpl implements IProductService {
    @Autowired
    ISeckillActivityService seckillActivityService;
    @Autowired
    ISeckillGoodsService  seckillGoodsService;
    @Autowired
    IPageService pageService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private CacheBloomFilter<String> cacheBloomFilter;
    @Autowired
    private StreamBridge streamBridge;

    @Override
    public List<SeckillGoodsDTO> listTodaySeckillGoods() {
        // 获取今天的活动
        List<SeckillActivityDTO> activityList = seckillActivityService.listAllByToday();
        // 提取活动的id
        List<Integer> activityIdList = activityList.stream().map(SeckillActivityDTO::getId).toList();
        // 获取活动对应的商品
        List<SeckillGoodsDTO> goodsList = new ArrayList<>();
        for (Integer activityId : activityIdList){
            // 获取活动对应的商品（加入缓存，过期时间为24小时）
            goodsList.addAll(seckillGoodsService.listByActivityId(activityId));
        }
        return goodsList;
    }

    @Override
    public void generateHtml() throws Exception {
        // 获取今天的活动
        List<SeckillActivityDTO> activityList = seckillActivityService.listAllByToday();
        // 提取活动的id
        List<Integer> activityIdList = activityList.stream().map(SeckillActivityDTO::getId).toList();
        // 生成静态页面
        for (Integer activityId : activityIdList){
            pageService.generateProductTemplate(activityId);
        }
    }

    @Override
    public void loadStockCache() {
        // 获取今天的活动
        List<SeckillActivityDTO> activityList = seckillActivityService.listAllByToday();
        // 提取活动的id
        List<Integer> activityIdList = activityList.stream().map(SeckillActivityDTO::getId).toList();
        System.out.println("查到的活动数量：" + activityList.size());
        for (Integer activityId : activityIdList){
            // 获取活动对应的商品
            List<SeckillGoodsDTO> goodsList = seckillGoodsService.listByActivityId(activityId);
            // 缓存商品
            for (SeckillGoodsDTO goods : goodsList){
                // 缓存商品库存
                // 以seckill+活动id+商品id作为为key
                String key = String.format("seckill-%s-%s",activityId,goods.getSkuId());
                redisTemplate.opsForValue().set(key,goods.getStoreCount());
                redisTemplate.expire(key, 1, TimeUnit.DAYS);
                // 缓存商品库存布隆过滤器
                cacheBloomFilter.add(key);
            }
        }
    }
    @Autowired
    private RedissonClient redissonClient;

    @Override
    public void decreaseStock(StockDeductDTO stockDeductDTO) {
        // 1. 创建锁
        // 1.1 构建锁的key
        String lockKey = "lock:seckill:" + stockDeductDTO.getActivityId()
                + ":" + stockDeductDTO.getSkuId();
        // 1.2 创建锁对象
        RLock lock = redissonClient.getLock(lockKey);
        // 2. 构建库存key
        String stockKey = "seckill-" + stockDeductDTO.getActivityId() + "-" + stockDeductDTO.getSkuId();
// 判断布隆过滤器中是否包含key
        if(!cacheBloomFilter.mightContain(stockKey)){
            log.warn("商品不存在");
            throw new BusinessException(7003, "库存不存在");
        }
        try {
            // 3. 尝试获取锁（等待3秒，锁自动释放时间10秒）
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                log.warn("获取分布式锁失败");
                throw new BusinessException(7001, "系统繁忙，请稍后重试");
            }
            log.info("获取分布式锁成功，开始扣减库存");
            // 4. 查询库存（现在是在锁保护下执行）
            int count = Integer.parseInt(redisTemplate.opsForValue().get(stockKey).toString());
            // 5. 判断并扣减库存
            if (count > 0) {
                Long remainCount = redisTemplate.opsForValue().decrement(stockKey);
                log.info("库存扣减成功，剩余库存: {}", remainCount);
                // 在扣减 Redis 成功后添加：
                Map<String, Object> msg = new HashMap<>();
                msg.put("activityId", stockDeductDTO.getActivityId());
                msg.put("skuId", stockDeductDTO.getSkuId());
                msg.put("quantity", stockDeductDTO.getQuantity());
                streamBridge.send("stockSync-out-0", JSON.toJSONString(msg));

            } else {
                log.warn("库存不足，当前库存: {}", count);
                throw new BusinessException(ResultCodeEnum.STOCK_SHORTAGE);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取锁被中断", e);
            throw new BusinessException(7002, "系统异常");
        } finally {
            // 6. 释放锁（必须检查是否当前线程持有）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放分布式锁");
            }
        }
    }
}

