package com.example.mall.product.controller;

import com.example.mall.api.product.dto.ProductDetailDTO;
import com.example.mall.product.service.IPageService;
import com.example.mall.product.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/page")
public class PageController {
    @Autowired
    private IPageService pageService;
    @GetMapping("/generate/{spuId}")
    public String generateProductTemplate(@PathVariable Long spuId) throws Exception {
        String url = pageService.generateProductTemplate(spuId);
        return url;
    }
}