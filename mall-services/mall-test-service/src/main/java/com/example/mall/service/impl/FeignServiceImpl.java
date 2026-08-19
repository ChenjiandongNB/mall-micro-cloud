package com.example.mall.service.impl;

import com.example.mall.api.product.CategoryFeignClient;
import com.example.mall.api.product.dto.CategoryDTO;
import com.example.mall.api.user.ShippingAddressDTO;
import com.example.mall.api.user.ShippingAddressFeignClient;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.common.vo.Result;
import com.example.mall.service.IFeignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeignServiceImpl implements IFeignService {
    @Autowired
    private ShippingAddressFeignClient shippingAddressFeignClient;
    @Override
    public List<ShippingAddressDTO> listAddressByUserId(String userId) {
        Result result = JsonUtils.toObj(shippingAddressFeignClient.listById(userId), Result.class);
        // 如果获取结果不成功，则抛出异常
        if (!result.getCode().equals(ResultCodeEnum.SUCCESS.getCode())) {
            throw new BusinessException(result.getCode(), result.getMsg());
        }
        return (List<ShippingAddressDTO>)result.getData();
    }

    @Autowired
    private CategoryFeignClient categoryFeignClient;

    @Override
    public List<CategoryDTO> listLevelOne() {
        Result result = JsonUtils.toObj(categoryFeignClient.listLevelOne(), Result.class);
        if (!result.getCode().equals(ResultCodeEnum.SUCCESS.getCode())) {
            throw new BusinessException(result.getCode(), result.getMsg());
        }
        return (List<CategoryDTO>)result.getData();
    }

    @Override
    public List<CategoryDTO> listChildren(Integer parentId) {
        Result result = JsonUtils.toObj(categoryFeignClient.listChildren(parentId), Result.class);
        if (!result.getCode().equals(ResultCodeEnum.SUCCESS.getCode())) {
            throw new BusinessException(result.getCode(), result.getMsg());
        }
        return (List<CategoryDTO>)result.getData();
    }
}
