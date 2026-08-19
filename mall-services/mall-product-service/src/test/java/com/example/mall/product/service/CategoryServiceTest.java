package com.example.mall.product.service;

import com.example.mall.api.product.dto.CategoryDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class CategoryServiceTest {
    @Autowired
    private ICategoryService categoryService;
    @Test
    public void listAll() {
        List<CategoryDTO> categoryDTOS = categoryService.listAll();
        System.out.println(categoryDTOS);
    }
}