package com.example.mall.product.mapper;

import com.example.mall.product.domain.entity.SkuInfo;
import com.example.mall.product.mapper.SkuInfoMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author zszha
 * @version 1.0
 * @date 2026/6/12 09:04
 */
@SpringBootTest // 启动测试类
public class SkuInfoMapperTest {
    @Autowired // 注入Mapper,对Mapper接口进行测试
    private SkuInfoMapper skuInfoMapper;
    @Test // 测试方法,启动测试方法
    // 测试插入商品
    public void testInsert() {
        SkuInfo skuInfo = new SkuInfo();
        // 将id生成策略设置为@TableId(type  = IdType.ASSIGN_ID)
        skuInfo.setSpuId(1L);
        skuInfo.setPrice(100.0);
        skuInfo.setSkuName("测试商品");
        // 插入数据  skuInfoMapper.insert(skuInfo);  自动填充属性值
        skuInfoMapper.insert(skuInfo);
    }
    @Test
    // 测试查询商品
    public void testSelect() {
        // 查询商品ID = 1的记录，确保数据库中有此记录
        SkuInfo skuInfo = skuInfoMapper.selectById(1L);
        System.out.println(skuInfo);
    }
}
