package com.example.mall.api.seckill.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SeckillGoodsUpdateDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer secki11Price;
    private Integer num;    
    private Integer storeCount;    
    private Integer activityId;
}