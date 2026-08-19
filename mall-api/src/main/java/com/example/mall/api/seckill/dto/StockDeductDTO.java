package com.example.mall.api.seckill.dto;

import lombok.Data;

@Data
public class StockDeductDTO {
    private Integer activityId;
    private Long skuId;
    private Integer quantity = 1;
}