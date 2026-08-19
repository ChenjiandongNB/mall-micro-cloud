package com.example.mall.order.controller;

import com.example.mall.api.pay.dto.OrderInfoUpdateDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.common.vo.Result;
import com.example.mall.order.entity.OrderInfo;
import com.example.mall.order.service.IOrderInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author zhangsan
 * @since 2026-07-29
 */
@RestController
@RequestMapping("/orderInfo")
public class OrderInfoController {
    @Autowired
    private IOrderInfoService orderInfoService;
    /**
     * 修改订单
     * @param orderInfoUpdateDTO
     * @return
     */
    @PutMapping("/update")
    public Result update(@RequestBody OrderInfoUpdateDTO orderInfoUpdateDTO){
        // 转换
        OrderInfo orderInfo = JsonUtils.toObj(orderInfoUpdateDTO, OrderInfo.class);
        // 修改
        System.out.println("收到的 status: " + orderInfoUpdateDTO.getStatus());
        orderInfoService.updateById(orderInfo);
        return Result.success();
    }
    /**
     * 获取订单状态
     * @param orderId
     * @return
     */
    @GetMapping("/getOrderStatus/{orderId}")
    public int getOrderStatus(@PathVariable String orderId){
        return orderInfoService.getOrderStatus(orderId);
    }
}
