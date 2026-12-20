package com.example.mall.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.api.cart.CartFeignClient;
import com.example.mall.api.order.dto.OrderCreateDTO;
import com.example.mall.api.order.dto.OrderDTO;
import com.example.mall.api.order.dto.OrderItemsDTO;
import com.example.mall.api.order.dto.OrderQueryDTO;
import com.example.mall.api.pay.dto.PayCreateDTO;
import com.example.mall.api.product.SkuInfoFeignClient;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.common.vo.Result;
import com.example.mall.order.entity.OrderInfo;
import com.example.mall.order.entity.OrderItems;
import com.example.mall.order.service.IMessageSendService;
import com.example.mall.order.service.IOrderInfoService;
import com.example.mall.order.service.IOrderItemsService;
import com.example.mall.order.service.IOrderService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements IOrderService {
    @Autowired
    private IOrderInfoService orderInfoService;
    @Autowired
    private IOrderItemsService orderItemsService;
    @Autowired
    private SkuInfoFeignClient skuInfoFeignClient;
    @Autowired
    private CartFeignClient cartFeignClient;
    @Autowired
    private IMessageSendService messageSendService;
    @GlobalTransactional
    @Override
    public PayCreateDTO create(OrderCreateDTO orderCreateDTO) throws Exception {
        // 1. 分离数据
        // 1.1 订单数据
        OrderInfo orderInfo = JsonUtils.toObj(orderCreateDTO, OrderInfo.class);
        // 1.2 订单明细数据
        List<OrderItems> orderItemsList = JsonUtils.toList(orderCreateDTO.getOrderItemsList(), OrderItems.class);
        // 1.3 购物车ID集合
        List<String> cartIds = JsonUtils.toList(orderCreateDTO.getCartIds(), String.class);
        // 1. 库存扣减
        // 1.1 获取库存扣减数据
        Map<Long, Integer> deductMap = orderItemsList.stream().collect(
                Collectors.toMap(OrderItems::getSkuId, OrderItems::getQuantity)
        );
        // 1.2 批量扣减库存
        Result stockResult = skuInfoFeignClient.deductStock(deductMap);
        if (!stockResult.getCode().equals(ResultCodeEnum.SUCCESS.getCode())) {
            throw new BusinessException(stockResult.getCode(), stockResult.getMsg());
        }
        // 2. 保存订单
        // 2.1 生成订单编号（订单和订单明细编号一致）,基于雪花算法的分布式唯一ID
        String orderId = IdWorker.getIdStr();
        // 2.2 保存订单明细
        // 2.2.1 计算金额和合计金额
        double totalAmount = 0.0;
        for (OrderItems item : orderItemsList) {
            // 计算金额
            double amount = item.getPrice() * item.getQuantity();
            item.setAmount(amount); // 设置金额
            item.setOrderId(orderId); // 设置订单编号
            // 计算合计金额
            totalAmount += amount;
        }
        // 2.2.2 保存订单明细
        orderItemsService.saveBatch(orderItemsList);
        // 2.3 保存订单
        orderInfo.setOrderId(orderId); // 设置订单编号
        orderInfo.setTotalAmount(totalAmount); // 设置总金额

        // 手动加一个异常，模拟订单保存失败
//        int x = 10 / 0;   // ← 加这一行

        orderInfoService.save(orderInfo);
        // 3. 删除购物车
        messageSendService.sendDeleteCartMsg(orderId, cartIds);
        // 4. 发送回查消息
        messageSendService.sendOrderCheckMsg(orderInfo.getUserId(), orderId);
        // 4. 创建支付数据
        PayCreateDTO payCreateDTO = createPayCreateDTO(orderId, orderItemsList);
        return payCreateDTO;
    }

    /**
     * 创建支付数据
     * @param orderId
     * @param orderItemsList
     * @return
     */
    private PayCreateDTO createPayCreateDTO(String orderId,List<OrderItems> orderItemsList) {
        PayCreateDTO payCreateDTO = new PayCreateDTO();
        payCreateDTO.setOrderId(orderId);
        StringBuffer body = new StringBuffer();
        double totalAmount = 0.0;
        for(OrderItems item : orderItemsList){
            body.append(item.getSkuName() + "\t" + item.getQuantity() + "\t" + item.getPrice() + "\n");
            totalAmount += item.getAmount();
        }
        payCreateDTO.setBody(body.toString());
        payCreateDTO.setSubject("PC订单支付");
        payCreateDTO.setTotalAmount(totalAmount);
        return payCreateDTO;
    }

    @Override
    public Page<OrderDTO> page(OrderQueryDTO query) {
        // 获取订单集合
        Page<OrderDTO> result = orderInfoService.page(query);
        List<OrderDTO> orderList = result.getRecords();
        // 封装订单中订单明细
        List<OrderDTO> records = orderList.stream().map(order -> {
            // 获取订单明细
            List<OrderItemsDTO> orderItems = orderItemsService.listByOrderId(order.getOrderId());
            order.setOrderItemsList(orderItems);
            return order;
        }).collect(Collectors.toList());
        // 封装数据
        result.setRecords(records);
        return result;
    }
    @Override
    public void removeById(String orderId) { // 【修改】参数类型 Long → String，雪花算法生成的订单ID是String
        // 1. 先查询订单明细，获取要恢复的库存数据
        List<OrderItemsDTO> orderItemsList = orderItemsService.listByOrderId(orderId);

        // 2. 构建恢复库存的 Map<skuId, quantity>
        if (orderItemsList != null && !orderItemsList.isEmpty()) {
            Map<Long, Integer> restoreMap = orderItemsList.stream()
                    .collect(Collectors.toMap(
                            OrderItemsDTO::getSkuId,   // 【修复】listByOrderId已查询skuId字段，此处不会为null
                            OrderItemsDTO::getQuantity
                    ));
            // 3. 远程调用商品服务恢复库存
            skuInfoFeignClient.restoreStock(restoreMap);
            System.out.println("库存回滚成功");
        }

        // 4. 删除订单
        orderInfoService.removeById(orderId);
        orderItemsService.removeByOrderId(orderId);
        System.out.println("删除订单成功");
    }

}
