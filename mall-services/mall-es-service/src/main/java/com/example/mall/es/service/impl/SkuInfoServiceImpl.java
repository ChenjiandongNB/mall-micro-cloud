package com.example.mall.es.service.impl;

import com.example.mall.api.product.SkuInfoFeignClient;
import com.example.mall.api.product.dto.SkuInfoDTO;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.common.vo.Result;
import com.example.mall.es.domain.entity.SkuInfo;
import com.example.mall.es.mapper.SkuInfoMapper;
import com.example.mall.es.service.ISkuInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SkuInfoServiceImpl implements ISkuInfoService {
    @Autowired
    private SkuInfoMapper skuInfoMapper;
    @Autowired
    private SkuInfoFeignClient skuInfoFeignClient;
    @Override
    public void saveAll() {
        Result<List<SkuInfoDTO>> result = skuInfoFeignClient.listAll();
        if(result.getCode() != 200){
            throw  new BusinessException(result.getCode(),result.getMsg());
        }
        List<SkuInfo> skuInfo = JsonUtils.toList(result.getData(), SkuInfo.class);
        skuInfoMapper.saveAll(skuInfo);
    }
    @Override
    public void save(SkuInfoDTO skuInfoDTO) {
        SkuInfo skuInfo = JsonUtils.toObj(skuInfoDTO, SkuInfo.class);
        skuInfoMapper.save(skuInfo);
    }
    @Override
    public void deleteById(String id) {
        skuInfoMapper.deleteById(id);
    }
    @Override
    public void updateById(SkuInfoDTO skuInfoDTO) {
        SkuInfo skuInfo = JsonUtils.toObj(skuInfoDTO, SkuInfo.class);
        skuInfoMapper.deleteById(skuInfo.getId());
        skuInfoMapper.save(skuInfo);
    }
    @Override
    public SkuInfoDTO findById(String  id) {
        Optional<SkuInfo> optional = skuInfoMapper.findById(id);
        if (!optional.isPresent()){
            return null;
        }
        SkuInfoDTO skuInfoDTO = JsonUtils.toObj(optional.get(), SkuInfoDTO.class);
        return skuInfoDTO;
    }
    @Override
    public List<SkuInfoDTO> findByCategoryId(Long categoryId) {
        List<SkuInfo> skuInfoList = skuInfoMapper.findByCategoryId(categoryId);
        List<SkuInfoDTO> skuInfoDTOList = JsonUtils.toList(skuInfoList, SkuInfoDTO.class);
        return skuInfoDTOList;
    }
    @Override
    public List<SkuInfoDTO> findByPriceBetween(Double min, Double max) {
        List<SkuInfo> skuInfoList = skuInfoMapper.findByPriceBetween(min, max);
        List<SkuInfoDTO> skuInfoDTOList = JsonUtils.toList(skuInfoList, SkuInfoDTO.class);
        return skuInfoDTOList;
    }
}