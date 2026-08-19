package com.example.mall.domain;

import lombok.Getter;

import java.util.concurrent.locks.ReentrantLock;

public class Stock {
    private static Stock instance;
    private Integer stockNum = 10;
    @Getter
    private Long version = 0L;
    private ReentrantLock lock = new ReentrantLock();
    private Stock() {}
    public static Stock getInstance() {
        if (instance == null) {
            instance = new Stock();
        }
        return instance;
    }

    /**
     * 不加锁减库存
     * @throws Exception
     */
    public void dcount() throws Exception {
        if (stockNum > 0) {
            Thread.sleep(100); // 模拟修改延时
            stockNum--;
            version++;
        }else {
            throw new Exception("库存不足");
        }

    }

    /**
     * 加乐观锁减库存
     * @param num
     * @param currentVersion
     * @throws Exception
     */
    public void dcount(int num,long currentVersion) throws Exception {
        if (stockNum > 0) {
            Thread.sleep(100);
            if (currentVersion == version) {
                stockNum -= num;
                version++;
            }else {
                throw new Exception("并发操作异常");
            }
        }else {
            throw new Exception("库存不足");
        }
    }

    /**
     * 加悲观锁减库存
     * @param num
     * @throws Exception
     */
    public void dcount(int num) throws  Exception{
        try {
            lock.lock();// 获取锁
            if(stockNum > 0){
                Thread.sleep(100);
                stockNum -= num;
                version++;
            }else {
                throw new Exception("库存不足");
            }
        }finally {
            lock.unlock(); // 释放锁
        }
    }

   public String toString() {
        return "Stock{" +
                "stockNum=" + stockNum +
                ", version=" + version +
                '}';
    }
} 