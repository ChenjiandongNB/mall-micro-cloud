package com.example.mall.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.api.order.dto.OrderDTO;
import com.example.mall.api.order.dto.OrderQueryDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.order.entity.OrderInfo;
import com.example.mall.order.mapper.OrderInfoMapper;
import com.example.mall.order.service.IOrderInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-07-29
 */
@Service
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements IOrderInfoService {
    @Override
    public Page<OrderDTO> page(OrderQueryDTO query) {
        // 👇 改用 LambdaQueryWrapper（不是 ChainWrapper）
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();

        if (query.getUserId() != null) {
            wrapper.eq(OrderInfo::getUserId, query.getUserId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(OrderInfo::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime)
                .select(OrderInfo::getOrderId, OrderInfo::getCreateTime, OrderInfo::getTotalAmount);

        Page<OrderInfo> page = new Page<>(query.getPageNum(), query.getPageSize());
        Page<OrderInfo> result = super.page(page, wrapper);   // 👈 传 LambdaQueryWrapper

        List<OrderDTO> records = JsonUtils.toList(result.getRecords(), OrderDTO.class);
        Page<OrderDTO> pageResult = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        pageResult.setRecords(records);
        return pageResult;
    }

    @Override
    public int getOrderStatus(String orderId) {
        OrderInfo orderInfo = this.getById(orderId);
        if (orderInfo != null){
            return orderInfo.getStatus();
        }
        return 0;
    }
}
