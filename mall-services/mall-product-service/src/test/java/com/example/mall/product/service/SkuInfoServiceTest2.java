package com.example.mall.product.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.example.mall.api.product.dto.CategoryDTO;
import com.example.mall.product.domain.entity.SkuInfo;
import com.example.mall.product.mapper.SkuInfoMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class SkuInfoServiceTest2 {
    @Autowired
    private ISkuInfoService skuInfoService;

    @Autowired
    SkuInfoMapper skuInfoMapper;



    // 测试查询类别为61且价格5000-7000的sku信息
  //  SELECT * FROM sku_info WHERE category_id = 61 and price BETWEEN  5000 and 7000;
   // QueryChainWrapper    LambdaQueryChainWrapper


    @Test
    public void testQuery() {

        //创建了一个查询条件构造对象
        LambdaQueryChainWrapper<SkuInfo> queryChainWrapper =
                new LambdaQueryChainWrapper<>(skuInfoService.getBaseMapper());


        // 链式调用：多条件为并且。注意：设置非法SQL插件，强制走索引，如果没有创建索引，则报非法SQL，SQL未使用到索引
        List<SkuInfo> list = queryChainWrapper
                .eq(SkuInfo::getCategoryId, 61) // 筛选条件    SkuInfo::getCategoryId  ==> skuInfo -> skuInfo.getCategoryId()
                .between(SkuInfo::getPrice, 5000, 7000) // 筛选条件
                .select(SkuInfo::getId, SkuInfo::getSkuName, SkuInfo::getPrice) // 筛选字段
                .list();// 最终方法（结果集）
        System.out.println("jsonList集合");
        String jsonString = JSON.toJSONString(list);
        System.out.println(jsonString);

        List<CategoryDTO> categoryDTO = JSON.parseArray(jsonString, CategoryDTO.class);
        System.out.println(categoryDTO);

        System.out.println(list);
    }


    @Test
    public void testQuery1() {

        //创建了一个查询条件构造对象
       QueryChainWrapper<SkuInfo> queryChainWrapper =
                new QueryChainWrapper<>(skuInfoService.getBaseMapper());


        // 链式调用：多条件为并且。注意：设置非法SQL插件，强制走索引，如果没有创建索引，则报非法SQL，SQL未使用到索引
        List<SkuInfo> list = queryChainWrapper
                .eq("category_id", 61) // 筛选条件    SkuInfo::getCategoryId  ==> skuInfo -> skuInfo.getCategoryId()
                .between("price", 5000, 7000) // 筛选条件
                .select("id","sku_name") // 筛选字段
                .list();// 最终方法（结果集）
        System.out.println(list);
    }
    @Test
    // 测试条件更新：类别为61且价格<1000的sku库存+100
    // UPDATE sku_info SET num = num + 100 WHERE category_id = 61 and price < 1000;

    public void testUpdate() {
        LambdaUpdateChainWrapper<SkuInfo> updateChainWrapper =
                new LambdaUpdateChainWrapper<>(skuInfoService.getBaseMapper());

                updateChainWrapper
                .eq(SkuInfo::getCategoryId, 61) // 筛选条件
                .lt(SkuInfo::getPrice, 1000) // 筛选条件
                .set(SkuInfo::getNum,  100) // 更新
//                .setSql("num = num + 100")
                .update();
    }
}