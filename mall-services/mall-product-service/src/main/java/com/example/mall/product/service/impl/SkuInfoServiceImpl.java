package com.example.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.example.mall.api.product.dto.ProductDTO;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.product.domain.entity.SkuInfo;
import com.example.mall.product.mapper.SkuInfoMapper;
import com.example.mall.product.service.ISkuInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-06-11
 */
@Service
public class SkuInfoServiceImpl extends ServiceImpl<SkuInfoMapper, SkuInfo> implements ISkuInfoService {
    @Override
    public List<ProductDTO> listBySpuId(Long spuId) {
        // 创建条件构造器
        LambdaQueryChainWrapper<SkuInfo> query = new LambdaQueryChainWrapper<>(getBaseMapper());
        List<SkuInfo> list = query.eq(SkuInfo::getSpuId, spuId)
                .select(SkuInfo::getId, SkuInfo::getSpuId, SkuInfo::getSkuName, SkuInfo::getPrice, SkuInfo::getSkuDefaultImg, SkuInfo::getImages , SkuInfo::getSkuAttribute)
                .list();
        // 转换为DTO
        return JsonUtils.toList(list, ProductDTO.class);
    }

    public void updateBySpuId(Long spuId, String ossUrl) {
        LambdaUpdateChainWrapper<SkuInfo> updateChainWrapper = new LambdaUpdateChainWrapper(baseMapper);
        updateChainWrapper.eq(SkuInfo::getSpuId, spuId)
                .set(SkuInfo::getHtmlUrl, ossUrl)
                .update();
    }

    @Override
    public void decreaseStock(Map<Long,Integer> deductMap) {
        // 安全检查
        if(deductMap == null || deductMap.isEmpty()){
            // 建议5002错误用枚举表示，方便后续扩展
            throw new BusinessException(5002, "没有有效的商品扣减数据");
        }
        // 提取key(商品ID)
        List<Long> skuIds = deductMap.keySet().stream().collect(Collectors.toList());
        // 查询商品库存信息
        List<SkuInfo> skuInfos = baseMapper.selectByIds(skuIds);
        // 提取更新数据
        List<SkuInfo> updateList = new ArrayList<>();
        for (SkuInfo skuInfo : skuInfos) {
            // 判断库存是否充足
            if (skuInfo.getNum() < deductMap.get(skuInfo.getId())) {
                throw new BusinessException(ResultCodeEnum.STOCK_SHORTAGE);
            }
            // 扣减库存
            skuInfo.setNum(skuInfo.getNum() - deductMap.get(skuInfo.getId()));
            // 添加更新数据
            updateList.add(skuInfo);
        }
        // 批量更新
        baseMapper.updateById(updateList);
    }
    @Override
    public void restoreStock(Map<Long, Integer> restoreMap) {
        // 安全检查
        if (restoreMap == null || restoreMap.isEmpty()) {
            return;
        }
        // 提取商品ID
        List<Long> skuIds = restoreMap.keySet().stream().collect(Collectors.toList());
        // 查询商品信息
        List<SkuInfo> skuInfos = baseMapper.selectByIds(skuIds);
        // 提取更新数据
        List<SkuInfo> updateList = new ArrayList<>();
        for (SkuInfo skuInfo : skuInfos) {
            // 恢复库存（做加法）
            skuInfo.setNum(skuInfo.getNum() + restoreMap.get(skuInfo.getId()));
            updateList.add(skuInfo);
        }
        // 批量更新
        baseMapper.updateById(updateList);
    }


}
