package com.example.mall.user.util;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * @author zszha
 * @version 1.0
 * @date 2026/7/8 11:19
 */
public class MD5Test {
    public static void main(String[] args) {
        String password = "123456";
        //不可逆加密   彩虹表：很多个md5加密后的值，通过加密后的值反推原始值
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        System.out.println(md5Password);
    }

}
