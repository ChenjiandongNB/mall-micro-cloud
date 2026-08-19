package com.example.mall.controller;

import com.example.mall.domain.Stock;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/lock")
public class LockController {
    /**
     * 测试乐观锁
     * @return
     */
    @PutMapping("/unlock")
    public void unlock()  {
        Stock stock = Stock.getInstance();
        try {
            stock.dcount();
            System.out.println(stock.toString());
        }catch (Exception e){
            System.out.println(stock.toString() + e.getMessage());
        }

    }
    @PutMapping("/optimistic")
    public void optimistic()  {
       Stock stock = Stock.getInstance();
       Long version = stock.getVersion();
        try {
            stock.dcount(1,version);
            System.out.println(stock.toString());
        } catch (Exception e) {
            System.out.println(stock.toString() + e.getMessage());
        }
    }
    @PutMapping("/sync")
    public void sync() {
       Stock stock = Stock.getInstance();
        try {
            stock.dcount(1);
            System.out.println(stock.toString());
        } catch (Exception e) {
            System.out.println(stock.toString() + e.getMessage());
        }
    }
}