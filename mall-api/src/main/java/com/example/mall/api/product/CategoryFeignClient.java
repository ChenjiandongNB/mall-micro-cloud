package com.example.mall.api.product;

import com.example.mall.api.product.dto.CategoryDTO;
import com.example.mall.api.product.factory.CategoryFallbackFactory;
import com.example.mall.common.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        contextId = "category-feign" ,
        name = "mall-product-service",
        fallbackFactory = CategoryFallbackFactory.class   // 就加这一行
)
public interface CategoryFeignClient {
    /**
     * 获取一级类目
     */
    @GetMapping("/category/listLevelOne")
    Result<List<CategoryDTO>> listLevelOne();
    /**
     * 获取子级类目
     * @param parentId
     */
    @GetMapping("/listChildren/{parentId}")
    Result<List<CategoryDTO>> listChildren(@PathVariable("parentId") Integer parentId);
}
