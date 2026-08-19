package com.example.mall.product.controller;

import com.example.mall.product.domain.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

@Controller
public class ThymeleafController {
    @GetMapping("/th/demo")
    public String demo(ModelMap model){
        // 用于封装模板引擎的数据
        model.put("name","张三");
        model.put("age",18);
        model.put("nickName",null);


        User user = new User();
        user.setUserCode("zhangsan");
        user.setNickName("张三");
        User user1 = new User();
        user1.setUserCode("lisi");
        user1.setNickName("李四");
        ArrayList<User> users = new ArrayList<>();
        users.add(user);
        users.add(user1);
        model.put("users",users);


        HashMap<String, Object> map = new HashMap<>();
        map.put("name","张三");
        map.put("age",18);
        model.put("map",map);

        model.put("createTime", new Date());






        // 跳转到demo.html
        return "demo";
    }
}