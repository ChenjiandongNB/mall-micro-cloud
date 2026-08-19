package com.example.mall.controller;

import com.example.mall.domain.dto.ConnectDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {
    @Autowired
    private ConnectDTO connect;
    @GetMapping("/connect")
    public ConnectDTO getConnect(){
        return connect;
    }
}
