package com.example.mall.product.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class SaleAttributeValueServiceTest {
    @Autowired
    private ISaleAttributeValueService saleAttributeValueService;
    @Test
    public void listBySpuId() {
        System.out.println(saleAttributeValueService.listBySpuId(1L));
    }
}