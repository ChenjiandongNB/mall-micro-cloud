package com.example.mall.seckill.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 秒杀商品表
 * </p>
 *
 * @author zhangsan
 * @since 2026-08-14
 */
@Getter
@Setter
@ToString
@TableName("seckill_goods")
public class SeckillGoods implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("spu_id")
    private String spuId;

    @TableField("sku_id")
    private String skuId;

    @TableField("sku_name")
    private String skuName;

    @TableField("image")
    private String image;

    @TableField("price")
    private Integer price;

    @TableField("secki11_price")
    private Integer secki11Price;

    @TableField("num")
    private Integer num;

    @TableField("store_count")
    private Integer storeCount;

    @TableField("content")
    private String content;

    @TableField("activity_id")
    private Integer activityId;
}