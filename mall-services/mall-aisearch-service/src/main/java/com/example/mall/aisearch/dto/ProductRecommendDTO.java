package com.example.mall.aisearch.dto;

import com.example.mall.api.product.dto.ProductDTO;
import lombok.Data;

import java.util.List;

@Data
public class ProductRecommendDTO {
    private String summary;
    private List<ProductDTO> productList;
    private List<String> reason;
}
