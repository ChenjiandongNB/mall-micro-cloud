package com.example.mall.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.api.order.dto.OrderCreateDTO;
import com.example.mall.api.order.dto.OrderDTO;
import com.example.mall.api.order.dto.OrderQueryDTO;
import com.example.mall.api.pay.dto.PayCreateDTO;

public interface IOrderService {
    /**
     * 生成订单
     * @param orderCreateDTO
     * @throws Exception
     */
    PayCreateDTO create(OrderCreateDTO orderCreateDTO) throws Exception;

    /**
     * 分页查询订单
     * @param query
     * @return
     */
    Page<OrderDTO> page(OrderQueryDTO query);

    /**
     * 按订单ID删除订单（同时回滚库存）
     * @param orderId 订单ID（雪花算法生成的String类型）
     */
    void removeById(String orderId); // 【修改】参数类型 Long → String
}
