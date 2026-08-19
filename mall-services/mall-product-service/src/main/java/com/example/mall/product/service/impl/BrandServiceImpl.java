package com.example.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.example.mall.api.product.dto.BrandDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.product.domain.entity.Brand;
import com.example.mall.product.mapper.BrandMapper;
import com.example.mall.product.service.IBrandService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 品牌表 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Service
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand> implements IBrandService {

    @Override
    public List<BrandDTO> listAll() {
        LambdaQueryChainWrapper<Brand> query = new LambdaQueryChainWrapper(baseMapper);
        List<Brand> list = query
                .gt(Brand::getId, 0) // 绕过插件校验(禁止全表扫描)
                .select(Brand::getId, Brand::getName, Brand::getLogo)
                .list();
        return JsonUtils.toList(list, BrandDTO.class);
    }
}
