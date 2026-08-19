package com.example.mall.controller;

import com.example.mall.api.product.dto.CategoryDTO;
import com.example.mall.api.user.ShippingAddressDTO;
import com.example.mall.service.IFeignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/feign")
public class FeignController {
    @Autowired
    private IFeignService feignService;
    @GetMapping("/listAddressByUserId/{userId}")
    public List<ShippingAddressDTO> listAddressByUserId(@PathVariable String userId) {
        return feignService.listAddressByUserId(userId);
    }
    @GetMapping("/listLevelOne")
    public List<CategoryDTO> listLevelOne() {
        return feignService.listLevelOne();
    }
    @GetMapping("/listChildren/{parentId}")
    public List<CategoryDTO> listChildren(@PathVariable Integer parentId) {
        return feignService.listChildren(parentId);
    }
}
