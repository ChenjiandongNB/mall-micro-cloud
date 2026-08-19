package com.example.mall.seckill.service;

import java.util.List;

public interface IPageService {
    List<String> generateProductTemplate(Integer activityId) throws Exception;
}