package com.example.mall.product.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.api.product.dto.ProductDTO;
import com.example.mall.product.domain.entity.SkuInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class SkuInfoServiceTest {
    @Autowired
    private ISkuInfoService skuInfoService;

    @Test
    // 测试分页查询
    public void testPage() {
        // 创建条件构造器
        LambdaQueryChainWrapper<SkuInfo> queryChainWrapper =
                new LambdaQueryChainWrapper<>(skuInfoService.getBaseMapper());
        // 创建分页对象
        Page<SkuInfo> page = new Page<>(2, 3);

        Page<SkuInfo> pageResult = queryChainWrapper
                .eq(SkuInfo::getCategoryId, 61)
                .ge(SkuInfo::getPrice, 5000)  // >=5000
                .select(SkuInfo::getId, SkuInfo::getSkuName, SkuInfo::getPrice)
                .page(page);


        System.out.println("总记录数：" + pageResult.getTotal());
        System.out.println("当前页码：" + pageResult.getCurrent());
        System.out.println("页面大小：" + pageResult.getSize());
        System.out.println("总页数：" + pageResult.getPages());
        System.out.println("结果集：" + pageResult.getRecords());
    }

    @Test
    public void listBySpuId() {
        List<ProductDTO> productDTOS = skuInfoService.listBySpuId(1L);
        System.out.println(productDTOS);
    }
}