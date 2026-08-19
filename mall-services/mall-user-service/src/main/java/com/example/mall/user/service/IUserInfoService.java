package com.example.mall.user.service;

import com.example.mall.api.user.UserInfoDTO;
import com.example.mall.user.domain.entity.UserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 后台用户表 服务类
 * </p>
 *
 * @author zhangsan
 * @since 2026-07-08
 */
public interface IUserInfoService extends IService<UserInfo> {

    UserInfoDTO validate(String username, String password);

}
