package com.example.mall.user.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.example.mall.api.user.UserInfoDTO;
import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.user.domain.entity.UserInfo;
import com.example.mall.user.mapper.UserInfoMapper;
import com.example.mall.user.service.IUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 后台用户表 服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-07-08
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

    // 验证用户名和密码
    public UserInfoDTO validate(String username, String password) {
        // 创建条件构造器
        LambdaQueryChainWrapper<UserInfo> query = new LambdaQueryChainWrapper<>(getBaseMapper());
        // 查询用户(保证username唯一)
        UserInfo userInfo = query.eq(UserInfo::getUsername, username)
                .eq(UserInfo::getStatus,0)
                .one();
        // 验证用户和密码
        if (userInfo != null) {
            // 验证密码 是否正确  userInfo.getPassword()是Bcrypt.hsshpw()加密后的密码
            if (BCrypt.checkpw(password, userInfo.getPassword())){
                return JsonUtils.toObj(userInfo, UserInfoDTO.class);
            }else {
                throw new BusinessException(ResultCodeEnum.PASSWORD_ERR);
            }
        }else {
            throw new BusinessException(ResultCodeEnum.ACCOUNT_DISABLED);
        }
    }
}
