package com.example.mall.user.controller;

import com.example.mall.api.user.LoginDTO;
import com.example.mall.api.user.UserInfoDTO;
import com.example.mall.common.annotation.Login4j;
import com.example.mall.common.util.JwtUtil;
import com.example.mall.common.vo.Result;
import com.example.mall.user.service.IUserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户登录模块")
@RestController
public class LoginController {
    @Autowired
    private IUserInfoService userInfoService;
    @Autowired
    private JwtUtil jwtUtil;
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    @Login4j
    public UserInfoDTO login(@RequestBody LoginDTO loginDTO, HttpServletResponse response) {
        // 验证用户名和密码
        UserInfoDTO userInfoDTO = userInfoService.validate(loginDTO.getUsername(), loginDTO.getPassword());
        // 创建 token
        // 自定义载荷数据
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userInfoDTO.getId());
        claims.put("username", userInfoDTO.getUsername());
        claims.put("email", userInfoDTO.getEmail());
        // 生成Token
        String token = jwtUtil.login(Long.parseLong(userInfoDTO.getId()), claims);
        // 将token写入响应头，带加到前端
        response.setHeader("Authorization", token);
        return userInfoDTO;
    }
    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result logout(Long userId) {
        jwtUtil.logout(userId);
        return Result.success();
    }
}