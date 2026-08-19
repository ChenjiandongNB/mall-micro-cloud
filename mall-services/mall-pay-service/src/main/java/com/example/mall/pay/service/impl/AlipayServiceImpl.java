package com.example.mall.pay.service.impl;


import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.example.mall.api.pay.dto.PayCreateDTO;
import com.example.mall.pay.config.AlipayConfiguration;
import com.example.mall.pay.entity.PayLog;
import com.example.mall.pay.service.IAlipayService;
import com.example.mall.pay.service.IMessageSendService;
import com.example.mall.pay.service.IPayLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Transactional
public class AlipayServiceImpl implements IAlipayService {
    @Autowired
    private AlipayConfiguration alipayConfiguration;
    @Autowired
    private IPayLogService payLogService;
    @Autowired
    private StreamBridge streamBridge;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private IMessageSendService messageSendService;
    @Override
    public String pay(PayCreateDTO payCreateDTO) throws Exception {
        // 1. 创建默认的支付宝客户端实例
        AlipayClient alipayClient = new DefaultAlipayClient(alipayConfiguration.getAlipayConfig());
        // 2. 发送支付请求
        // AlipayTradePagePayRequest接口主要用于在PC网站上实现支付宝支付功能
        AlipayTradePagePayRequest alipayTradePagePayRequest = new AlipayTradePagePayRequest();
        // 设置异步通知地址
        alipayTradePagePayRequest.setNotifyUrl(alipayConfiguration.getNotifyUrl());
        // 设置返回地址
        alipayTradePagePayRequest.setReturnUrl(alipayConfiguration.getReturnUrl());
        // 构造业务请求参数（如果是电脑网页支付，product_code是必传参数）
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("out_trade_no", payCreateDTO.getOrderId());// 订单编号
        jsonObject.put("subject", payCreateDTO.getSubject());
        jsonObject.put("body", payCreateDTO.getBody());
        jsonObject.put("total_amount", payCreateDTO.getTotalAmount());// 订单总金额
        jsonObject.put("product_code", "FAST_INSTANT_TRADE_PAY");// 固定配置
        alipayTradePagePayRequest.setBizContent(jsonObject.toJSONString());
        // 3.请求支付宝接口，拿到响应结果
        String result = alipayClient.pageExecute(alipayTradePagePayRequest).getBody();
        return result;
    }
    @Override
    public void payNotify(Map<String, String[]> result) {
        System.out.println("========== 支付宝通知到了！ ==========");
        // 支付流水号
        String no = result.get("trade_no")[0];
        // 订单编号
        String orderId = result.get("out_trade_no")[0];
        // 订单金额
        String trade_no = result.get("total_amount")[0];
        // 写支付存根
        PayLog payLog = new PayLog();
        payLog.setId(no);
        payLog.setOrderId(orderId);
        payLog.setAmount(Double.parseDouble(trade_no));
        payLogService.save(payLog);
        messageSendService.sendUpdateStatusMsg(orderId);
    }

    @Override
    public String paymentCallbackVerify(String outTradeNo) throws Exception {
        /*
         * 如果支付日志表存在数据，则直接返回
         * 否则查询支付宝交易订单
         */
        // 1.查询支付日志表
        PayLog payLog = payLogService.getByOrderId(outTradeNo);
        if(payLog != null){
            return "TRADE_SUCCESS";
        }
        // 2.查询支付宝交易订单
        // 2.1 创建默认的支付宝客户端实例
        AlipayClient alipayClient = new DefaultAlipayClient(alipayConfiguration.getAlipayConfig());
        // 2.2 构造请求参数以调用接口
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        // 2.3 设置订单支付时传入的商户订单号
        model.setOutTradeNo(outTradeNo);
        // 2.4 发送查询请求
        request.setBizModel(model);
        AlipayTradeQueryResponse response = alipayClient.execute(request);
        // 如果返回成功，则写入支付日志表
        if(response.isSuccess()){
            payLog = new PayLog();
            payLog.setId(response.getTradeNo());
            payLog.setOrderId(outTradeNo);
            payLog.setAmount(Double.parseDouble(response.getTotalAmount()));
            payLogService.save(payLog);
            return "TRADE_SUCCESS";
        }else {
            return "TRADE_FAIL";
        }
    }
}