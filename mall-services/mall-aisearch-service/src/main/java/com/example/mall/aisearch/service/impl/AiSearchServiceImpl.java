package com.example.mall.aisearch.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.mall.aisearch.dto.ProductRecommendDTO;
import com.example.mall.aisearch.dto.SearchConditionDTO;
import com.example.mall.aisearch.feign.AiPythonFeignClient;
import com.example.mall.aisearch.service.IAiSearchService;
import com.example.mall.api.product.dto.ProductDTO;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.CamelCastUtils;
import com.example.mall.common.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiSearchServiceImpl implements IAiSearchService {

    private final AiPythonFeignClient aiPythonFeignClient;

    @Override
    public ProductRecommendDTO recommend(String query, String threadId) {
        validateQuery(query);
        Result<Object> response = aiPythonFeignClient.recommend(query, normalizeThreadId(threadId));
        validateResponse(response);

        JSONObject data = JSON.parseObject(JSON.toJSONString(response.getData()));
        ProductRecommendDTO result = CamelCastUtils.jsonToObject(data, ProductRecommendDTO.class);

        JSONArray productArray = data.getJSONArray("product_list");
        List<ProductDTO> products = new ArrayList<>();
        if (productArray != null) {
            for (Object item : productArray) {
                JSONObject productJson = JSON.parseObject(JSON.toJSONString(item));
                products.add(CamelCastUtils.jsonToObject(productJson, ProductDTO.class));
            }
        }
        result.setProductList(products);
        if (result.getReason() == null) {
            result.setReason(List.of());
        }
        return result;
    }

    @Override
    public SearchConditionDTO extract(String query) {
        validateQuery(query);
        Result<Object> response = aiPythonFeignClient.extract(query);
        validateResponse(response);

        JSONObject data = JSON.parseObject(JSON.toJSONString(response.getData()));
        return CamelCastUtils.jsonToObject(data, SearchConditionDTO.class);
    }

    private void validateQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new BusinessException(400, "查询内容不能为空");
        }
    }

    private String normalizeThreadId(String threadId) {
        return threadId == null || threadId.isBlank() ? "0" : threadId;
    }

    private void validateResponse(Result<Object> response) {
        if (response == null) {
            throw new BusinessException(80001, "AI服务无响应");
        }
        if (response.getCode() == null || response.getCode() != 200) {
            throw new BusinessException(80001, "AI服务返回异常：" + response.getMsg());
        }
        if (response.getData() == null) {
            throw new BusinessException(80001, "AI服务未返回数据");
        }
    }
}
