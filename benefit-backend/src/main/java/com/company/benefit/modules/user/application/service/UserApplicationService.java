package com.company.benefit.modules.user.application.service;

import com.company.benefit.modules.user.application.dto.LoginRequest;
import com.company.benefit.modules.user.application.dto.LoginResult;
import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.company.benefit.modules.user.domain.entity.UserAddress;

import java.util.List;

/**
 * 用户应用服务
 * 协调领域服务和基础设施层
 */
public interface UserApplicationService {
    
    /**
     * 用户登录
     */
    LoginResult login(LoginRequest request);
    
    /**
     * 用户登出
     */
    void logout(String token);
    
    /**
     * 验证token
     */
    AdminUser validateToken(String token);
    
    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddresses(Long userId);
    
    /**
     * 添加用户地址
     */
    UserAddress addUserAddress(UserAddress address);
    
    /**
     * 更新用户地址
     */
    UserAddress updateUserAddress(UserAddress address);
    
    /**
     * 删除用户地址
     */
    void deleteUserAddress(Long addressId);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);
}
