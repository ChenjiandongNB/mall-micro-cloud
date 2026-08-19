package com.example.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.product.domain.entity.User;
import com.example.mall.product.mapper.IUserMapper;

import com.example.mall.product.service.IUserService;
import org.springframework.stereotype.Service;

/**
 * @author zszha
 * @version 1.0
 * @date 2026/6/12 10:16
 */
@Service
public class IUserServiceImpl extends ServiceImpl<IUserMapper, User> implements IUserService {
}
