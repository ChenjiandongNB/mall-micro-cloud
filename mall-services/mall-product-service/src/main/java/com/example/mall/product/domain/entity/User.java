package com.example.mall.product.domain.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    // 改字段名
//    @JSONField(name = "user_id")
    private Long id;
    // 日期格式化  2026-06-15T15:15:38    2026-06-15
    @JSONField(format = "yyyy-MM-dd")
    private LocalDateTime createTime;
    // 不序列化该字段
    @JSONField(serialize = false)
    private String password;

    private String userCode;
    private String nickName;

}