package com.example.mall.api.user;

import com.example.mall.common.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// 同一服务下多个Feign客户端，通过contextId解决冲突
@FeignClient(
        name = "mall-user-service",
        contextId = "shipping-address-feign"
)
public interface ShippingAddressFeignClient {
    /**
     * 根据用户ID获取用户收货地址
     */
    @GetMapping("/user/shippingAddress/{userId}")
    Result<List<ShippingAddressDTO>> listById(@PathVariable("userId") String userId);
}
