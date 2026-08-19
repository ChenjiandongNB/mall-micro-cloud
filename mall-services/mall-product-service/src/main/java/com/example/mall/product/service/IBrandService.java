package com.example.mall.product.service;

import com.example.mall.api.product.dto.BrandDTO;
import com.example.mall.product.domain.entity.Brand;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 品牌表 服务类
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
public interface IBrandService extends IService<Brand> {

    List<BrandDTO> listAll();

}
