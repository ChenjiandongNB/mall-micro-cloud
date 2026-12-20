package com.example.mall.seckill.controller;

import com.example.mall.api.seckill.dto.StockDeductDTO;
import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.common.vo.Result;
import com.example.mall.seckill.service.IProductService;
import com.example.mall.seckill.service.impl.SeckillGoodsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

@RequestMapping("/product")
public class ProductController {
    @Autowired
    private IProductService productService;
    @Autowired
    private SeckillGoodsServiceImpl seckillGoodsService;

    @GetMapping("/listTodaySeckillGoods")
    public List<SeckillGoodsDTO> listTodaySeckillGoods() {
        return productService.listTodaySeckillGoods();
    }
    @GetMapping("/generateHtml")
    public void generateHtml() throws Exception {
        productService.generateHtml();
    }
    @GetMapping("/loadStockCache")
    public void loadStockCache() {
        productService.loadStockCache();
    }
    @PutMapping("/decreaseStock")
    public Result decreaseStock(@RequestBody StockDeductDTO stockDeductDTO) {
        productService.decreaseStock(stockDeductDTO);
        return Result.success();
    }
    @PutMapping("/syncStockToDb")
    public Result syncStockToDb(@RequestBody StockDeductDTO dto) {
        // 扣减数据库库存（Long 转 String）
        String skuId = String.valueOf(dto.getSkuId());
        seckillGoodsService.decreaseDbStock(dto.getActivityId(), skuId, dto.getQuantity());
        return Result.success();
    }

}