package com.example.mall.common.interceptor;

import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Slf4j
@Component
public class AuthorizationInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头获取网关密钥
        String secret = request.getHeader("X-Gateway-Secret");
        // ⬇️ 加这行日志
        log.info("===== 用户服务收到的 X-Gateway-Secret: {} =====", secret);
        if(secret == null || !secret.equals("mall-micro-8080")){
            ObjectMapper objectMapper = new ObjectMapper();
            response.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(response.getWriter(), Result.fail(ResultCodeEnum.FORBIDDEN));
            return false;
        }
        return true;
    }
}