package com.example.mall.es;

import com.example.mall.api.product.dto.SkuInfoDTO;
import com.example.mall.es.service.ISkuInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class SkuInfoServiceTest {
    @Autowired
    private ISkuInfoService skuInfoService;
    @Test
    public void findByCategoryId(){
        List<SkuInfoDTO> skuInfoDTOS = skuInfoService.findByCategoryId(61L);
        System.out.println(skuInfoDTOS);
    }
    @Test
    public void findByPriceBetween(){
        List<SkuInfoDTO> skuInfoDTOS = skuInfoService.findByPriceBetween(1000.0,5000.0);
        System.out.println(skuInfoDTOS);
    }
}