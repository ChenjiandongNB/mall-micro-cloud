package com.example.mall.product.service;

import com.example.mall.api.product.dto.BrandDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class CategoryBrandServiceTest {
    @Autowired
    private ICategoryBrandService categoryBrandService;

    @Autowired
    private IBrandService brandService;
    @Test
    public void listByFirstCategoryId() {
//        List<BrandDTO> list = categoryBrandService.listByFirstCategoryId(2);
//        System.out.println(list);
        List<BrandDTO> brandDTOS = categoryBrandService.listBySecondCategoryId(13);
        System.out.println(brandDTOS);

    }
    @Test
    public void listAll() {
        List<BrandDTO> list = brandService.listAll();
        System.out.println(list);
    }
}