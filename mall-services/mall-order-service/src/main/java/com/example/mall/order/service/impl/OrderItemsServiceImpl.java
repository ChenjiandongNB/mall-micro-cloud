package com.example.mall.order.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.api.order.dto.OrderItemsDTO;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.order.entity.OrderItems;
import com.example.mall.order.mapper.OrderItemsMapper;
import com.example.mall.order.service.IOrderItemsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单中所包含的商品 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-07-29
 */
@Service
public class OrderItemsServiceImpl extends ServiceImpl<OrderItemsMapper, OrderItems> implements IOrderItemsService {
    @Override
    public List<OrderItemsDTO> listByOrderId(String orderId) { // 【修改】参数类型 Long → String，因为订单ID是雪花算法生成的String
        // 创建条件构造器
        LambdaQueryChainWrapper<OrderItems> queryChainWrapper = new LambdaQueryChainWrapper<>(this.baseMapper);
        List<OrderItems> list = queryChainWrapper.eq(OrderItems::getOrderId, orderId)
                // 【修改】增加 OrderItems::getSkuId，否则转换DTO后skuId为null，后续Collectors.toMap会抛NPE
                .select(OrderItems::getSkuId, OrderItems::getSkuName, OrderItems::getImage, OrderItems::getPrice, OrderItems::getQuantity)
                .list();
        // 转换DTO
        return JsonUtils.toList(list, OrderItemsDTO.class);
    }

    @Override
    public void removeByOrderId(String orderId) { // 【修改】参数类型 Long → String，与listByOrderId保持一致
        LambdaUpdateChainWrapper<OrderItems> updateChainWrapper =
                new LambdaUpdateChainWrapper<>(baseMapper);
        updateChainWrapper.eq(OrderItems::getOrderId,orderId).remove();
    }
}
