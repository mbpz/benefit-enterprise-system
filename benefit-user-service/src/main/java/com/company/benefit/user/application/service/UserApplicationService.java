package com.company.benefit.user.application.service;

import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;
import com.company.benefit.user.domain.entity.User;

/**
 * 用户应用服务
 */
public interface UserApplicationService {
    
    /**
     * 用户登录
     */
    UserLoginResponse login(UserLoginRequest request);
    
    /**
     * 根据ID获取用户
     */
    User getUserById(Long userId);
    
    /**
     * 创建用户
     */
    User createUser(User user);
    
    /**
     * 更新用户
     */
    User updateUser(User user);
    
    /**
     * 删除用户
     */
    void deleteUser(Long userId);
}
