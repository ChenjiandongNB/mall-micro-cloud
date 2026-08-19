package com.example.mall.product.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.example.mall.product.domain.entity.SkuInfo;
import com.example.mall.product.domain.entity.User;
import com.example.mall.product.service.ISkuInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

@SpringBootTest
public class SkuInfoServiceTest1 {
    @Autowired
    private ISkuInfoService skuInfoService;

    @Test
    // 测试按id查询
    public void testGetById() {
//        SkuInfo skuInfo = skuInfoService.getById(2);
//
//        System.out.println(skuInfo);
        Optional<SkuInfo> optById = skuInfoService.getOptById(2);
        System.out.println(optById.get());
    }
    @Test
    // 测试保存或更新
    public void testSaveOrUpdate() {
        SkuInfo skuInfo = new SkuInfo();
        skuInfo.setId(100003L);
        skuInfo.setSpuId(100001L);
        skuInfo.setPrice(1000.0);
        skuInfo.setSkuName("测试商品");
        // 保存或更新:id不在则保存,否则更新
        skuInfoService.saveOrUpdate(skuInfo);
        SkuInfo skuInfo1 = new SkuInfo();
        skuInfo1.setId(100010L);
        skuInfo1.setPrice(2000.0);
        // 保存或更新:id不在则保存,否则更新
        skuInfoService.saveOrUpdate(skuInfo1);
        System.out.println(skuInfo1);
//        System.out.println(skuInfo1);
//        System.out.println("打印json字符串");
//        String jsonString = JSON.toJSONString(skuInfo1);
//        System.out.println(jsonString);
//
//        SkuInfo skuInfo2 = JSON.parseObject(jsonString, SkuInfo.class);
//        System.out.println(skuInfo2);
        User user = JSON.parseObject(JSON.toJSONString(skuInfo1), User.class);
        System.out.println(user);


    }
    @Test
    // 测试删除
    public void testDelete() {
        // 商品ID 100001在数据表中已存在，可删除，查看数据表是否为逻辑删除
        skuInfoService.removeById(100001L);
    }
    @Test
    // 测试批量保存或更新
    public void testSaveOrUpdateBatch() {
        SkuInfo skuInfo1 = new SkuInfo();
        skuInfo1.setId(200001L);
        skuInfo1.setSpuId(200001L);
        skuInfo1.setPrice(1000.0);
        skuInfo1.setSkuName("测试商品1");
        SkuInfo skuInfo2 = new SkuInfo();
        skuInfo2.setId(200002L);
        skuInfo2.setSpuId(200002L);
        skuInfo2.setPrice(2000.0);
        skuInfo2.setSkuName("测试商品2");
        List<SkuInfo> list = new java.util.ArrayList<>();
        list.add(skuInfo1);
        list.add(skuInfo2);
        skuInfoService.saveOrUpdateBatch(list);
    }
    @Test
    // 测试批量删除
    public void testDeleteBatchIds() {
        List<Long> list = new java.util.ArrayList<>();
        list.add(200001L);
        list.add(200002L);
        skuInfoService.removeBatchByIds(list);

//        AbstractWrapper   ctrl + Alt + B  访问当前类/接口的字类/实现类
    }
}