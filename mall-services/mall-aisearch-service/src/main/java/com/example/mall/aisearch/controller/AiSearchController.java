package com.example.mall.aisearch.controller;

import com.example.mall.aisearch.dto.ProductRecommendDTO;
import com.example.mall.aisearch.dto.SearchConditionDTO;
import com.example.mall.aisearch.service.IAiSearchService;
import com.example.mall.common.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class AiSearchController {

    private final IAiSearchService aiSearchService;

    @GetMapping("/recommend")
    public Result<ProductRecommendDTO> recommend(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") String threadId) {
        return Result.success(aiSearchService.recommend(query, threadId));
    }

    @GetMapping("/extract")
    public Result<SearchConditionDTO> extract(@RequestParam String query) {
        return Result.success(aiSearchService.extract(query));
    }
}
