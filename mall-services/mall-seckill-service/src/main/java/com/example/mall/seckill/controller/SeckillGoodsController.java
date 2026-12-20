package com.example.mall.seckill.controller;

import com.example.mall.api.seckill.dto.SeckillGoodsDTO;
import com.example.mall.api.seckill.dto.SeckillGoodsUpdateDTO;
import com.example.mall.common.vo.Result;
import com.example.mall.seckill.service.ISeckillGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController  // ← 让 Spring 知道这是个控制器
@RequestMapping("/seckillGoods")  // ← 加上路径前缀
public class SeckillGoodsController {
    @Autowired
    private ISeckillGoodsService seckillGoodsService;
    @GetMapping("/activity/{id}")
    public Result<List<SeckillGoodsDTO>> listByActivityId(@PathVariable("id") Integer id) {
        List<SeckillGoodsDTO> list = seckillGoodsService.listByActivityId(id);
        return Result.success(list);
    }
    @PutMapping("/activity/update")
    public Result updateByActivityId(@RequestBody SeckillGoodsUpdateDTO seckillGoods) {
        seckillGoodsService.updateByActivityId(seckillGoods);
        return Result.success();
    }
    @DeleteMapping("/activity/{id}")
    public Result deleteByActivityId(@PathVariable Integer id) {
        seckillGoodsService.removeByActivityId(id);
        return Result.success();
    }
}
