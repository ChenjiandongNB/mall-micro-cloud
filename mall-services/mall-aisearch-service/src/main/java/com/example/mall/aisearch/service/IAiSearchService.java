package com.example.mall.aisearch.service;

import com.example.mall.aisearch.dto.ProductRecommendDTO;
import com.example.mall.aisearch.dto.SearchConditionDTO;

public interface IAiSearchService {
    ProductRecommendDTO recommend(String query, String threadId);

    SearchConditionDTO extract(String query);
}
