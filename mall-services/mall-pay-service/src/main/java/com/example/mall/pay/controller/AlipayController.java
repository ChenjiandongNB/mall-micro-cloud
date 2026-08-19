package com.example.mall.pay.controller;

import com.example.mall.api.pay.dto.PayCreateDTO;
import com.example.mall.common.vo.Result;
import com.example.mall.pay.config.AlipayConfiguration;
import com.example.mall.pay.service.IAlipayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.alipay.api.AlipayConstants.CHARSET_UTF8;

@RestController
@RequestMapping("/alipay")
public class AlipayController {
    @Autowired
    private IAlipayService alipayService;
    @Autowired
    private AlipayConfiguration alipayConfiguration;
    @GetMapping("/pay")
    public void pay(PayCreateDTO payCreateDTO, HttpServletResponse response) throws Exception {
        // 调用业务
        String result = alipayService.pay(payCreateDTO);
        // 返回结果给前端:将表单直接输出到页面，用户点击后会跳转到支付宝支付页面
        response.setContentType("text/html;charset=" + CHARSET_UTF8);
        response.getWriter().write(result);
        response.getWriter().flush();
        response.getWriter().close();
    }
   
    @PostMapping("/notify")
    public void payNotify(HttpServletRequest request) {
        // 获取支付宝返回的各个参数
        Map<String, String[]> result = request.getParameterMap();
        // 检查交易状态是否为成功
        if ("TRADE_SUCCESS".equals(request.getParameter("trade_status"))) {
            // 通知处理
            alipayService.payNotify(result);
        }
    }
    @GetMapping("/payment/query/{orderId}")
    public Result queryPaymentResult(@PathVariable String orderId) throws Exception {
        String result = alipayService.paymentCallbackVerify(orderId);
        return Result.success(result);
    }
}