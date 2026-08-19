package com.example.mall.pay.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.pay.entity.PayLog;
import com.example.mall.pay.mapper.PayLogMapper;
import com.example.mall.pay.service.IPayLogService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 支付记录表 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-08-10
 */
@Service
public class PayLogServiceImpl extends ServiceImpl<PayLogMapper, PayLog> implements IPayLogService {
    public PayLog getByOrderId(String orderId) {
        LambdaQueryChainWrapper<PayLog> query = new LambdaQueryChainWrapper<>(baseMapper);
        PayLog payLog = query.eq(PayLog::getOrderId, orderId).one();
        return payLog;
    }

}
