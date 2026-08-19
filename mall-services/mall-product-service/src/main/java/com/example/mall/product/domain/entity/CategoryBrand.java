package com.example.mall.product.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Getter
@Setter
@ToString
@TableName("category_brand")
public class CategoryBrand implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    @TableId("category_id")
    private Integer categoryId;

    /**
     * 品牌ID
     */
//    @TableId("brand_id")
    private Integer brandId;
}
