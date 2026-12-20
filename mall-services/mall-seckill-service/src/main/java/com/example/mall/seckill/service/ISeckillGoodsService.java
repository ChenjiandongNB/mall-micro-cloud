package com.example.mall.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.api.seckill.dto.SeckillGoodsUpdateDTO;
import com.example.mall.seckill.entity.SeckillGoods;

import java.util.List;

public interface ISeckillGoodsService extends IService<SeckillGoods> {
    /**
     * 按活动id查询
     */
    List<SeckillGoodsDTO> listByActivityId(Integer activityId);
    /**
     * 按活动id删除
     */
    Boolean removeByActivityId(Integer activityId);
    /**
     * 按活动id修改
     */
    Boolean updateByActivityId(SeckillGoodsUpdateDTO seckillGoods);

    Boolean decreaseDbStock(Integer activityId, String skuId, Integer quantity);

}   