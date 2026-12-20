package com.example.mall.aisearch.dto;

import lombok.Data;

@Data
public class SearchConditionDTO {
    private String keyword;
    private Double minPrice;
    private Double maxPrice;
}
