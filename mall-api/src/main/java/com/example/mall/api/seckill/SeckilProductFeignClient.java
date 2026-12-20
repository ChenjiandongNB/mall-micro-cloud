package com.example.mall.api.seckill;

import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.api.seckill.dto.StockDeductDTO;
import com.example.mall.common.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "mall-seckill-service",contextId = "seckill-product-feign")
public interface SeckilProductFeignClient {
    @GetMapping("/product/listTodaySeckillGoods")
    Result<List<SeckillGoodsDTO>> listTodaySeckillGoods();

    @GetMapping("/product/generateHtml")
    void generateHtml() throws Exception;
    
    @GetMapping("/product/loadStockCache")
    void loadStockCache();
    @PutMapping("/product/syncStockToDb")
    void syncStockToDb(@RequestBody StockDeductDTO dto);

}