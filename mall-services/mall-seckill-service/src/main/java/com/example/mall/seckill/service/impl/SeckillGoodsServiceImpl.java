package com.example.mall.seckill.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.api.seckill.dto.SeckillGoodsUpdateDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.seckill.entity.SeckillGoods;
import com.example.mall.seckill.mapper.SeckillGoodsMapper;
import com.example.mall.seckill.service.ISeckillGoodsService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheNames = "seckill-goods")
public class SeckillGoodsServiceImpl extends ServiceImpl<SeckillGoodsMapper, SeckillGoods> implements ISeckillGoodsService {
    @Cacheable(key = "#activityId",unless = "#result.isEmpty()")
    @Override
    public List<SeckillGoodsDTO> listByActivityId(Integer activityId) {
        LambdaQueryChainWrapper<SeckillGoods> wrapper = new LambdaQueryChainWrapper<>(baseMapper);
        List<SeckillGoods> list = wrapper.eq(SeckillGoods::getActivityId, activityId).list();
        return JsonUtils.toList(list, SeckillGoodsDTO.class);
    }

    @CacheEvict(key = "activityId",allEntries = true)
    @Override
    public Boolean removeByActivityId(Integer activityId) {
        LambdaUpdateChainWrapper<SeckillGoods> wrapper = new LambdaUpdateChainWrapper<>(baseMapper);
        boolean removed = wrapper.eq(SeckillGoods::getActivityId, activityId).remove();
        return removed;
    }
    @CacheEvict(key = "#p0.activityId",allEntries = true)
    @Override
    public Boolean updateByActivityId(SeckillGoodsUpdateDTO seckillGoods) {
        SeckillGoods seckillGoodsEntity = JsonUtils.toObj(seckillGoods, SeckillGoods.class);
        LambdaUpdateChainWrapper<SeckillGoods> updateWrapper = new LambdaUpdateChainWrapper<>(baseMapper);
        return updateWrapper
                .eq(SeckillGoods::getActivityId, seckillGoods.getActivityId())
                .update(seckillGoodsEntity);
    }

    @Override
    public Boolean decreaseDbStock(Integer activityId, String skuId, Integer quantity) {
        LambdaUpdateChainWrapper<SeckillGoods> wrapper = new LambdaUpdateChainWrapper<>(baseMapper);
        return wrapper.eq(SeckillGoods::getActivityId, activityId)
                .eq(SeckillGoods::getSkuId, skuId)
                .setSql("store_count = store_count - " + quantity)
                .update();
    }

}