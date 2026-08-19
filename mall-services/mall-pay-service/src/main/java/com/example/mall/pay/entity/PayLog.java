package com.example.mall.pay.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 支付记录表
 * </p>
 *
 * @author zhangsan
 * @since 2026-08-10
 */
@Getter
@Setter
@ToString
@TableName("pay_log")
public class PayLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 支付流水号
     */
    @TableId("id")
    private String id;

    /**
     * 订单编号
     */
    @TableField("order_id")
    private String orderId;

    /**
     * 支付金额
     */
    @TableField("amount")
    private double amount;

    /**
     * 提交时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
