package com.example.mall.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @GetMapping("/query")
    public String queryInfo() {
        log.info("查询订单数据");
        return "正常查询订单数据";
    }
    @GetMapping("/degrade")
    public String degradeTest() throws InterruptedException {
        log.info("降级测试");
        // 模拟业务处理耗时：固定800ms，超过阈值500ms，判定为慢调用
        Thread.sleep(800);
        return "接口正常执行，业务请求处理完成";
    }

}
