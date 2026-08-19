package com.example.mall.product.domain.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 商品表
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Getter
@Setter
@ToString
@TableName("sku_info")
public class SkuInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * SPUID
     */
    @TableField("spu_id")
    private Long spuId;

    /**
     * 价格
     */
    @TableField("price")
    private Double price;

    /**
     * sku名称
     */
    @TableField("sku_name")
    private String skuName;

    /**
     * 商品规格描述
     */
    @TableField("sku_attribute")
    private String skuAttribute;

    /**
     * 数量
     */
    @TableField("num")
    private Integer num;

    /**
     * 品牌
     */
    @TableField("brand_id")
    private Long brandId;

    /**
     * 品牌名称
     */
    @TableField("brand_name")
    private String brandName;

    /**
     * 分类id
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 分类名称
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 商品图片
     */
    @TableField("sku_default_img")
    private String skuDefaultImg;

    /**
     * 商品图片列表
     */
    @TableField("images")
    private String images;

    /**
     * 商品状态（1：已下架 0：正常）
     */
    @TableField(value = "status",fill= FieldFill.INSERT)
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill= FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 商品状态（1：已删除 0：正常）
     */
    @TableField(value = "deleted",fill = FieldFill.INSERT)
    @TableLogic
    private Integer deleted;


    private String htmlUrl;


}
