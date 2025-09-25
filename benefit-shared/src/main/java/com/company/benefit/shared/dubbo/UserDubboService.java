package com.company.benefit.shared.dubbo;

import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;

/**
 * 用户服务Dubbo接口
 */
public interface UserDubboService {
    
    /**
     * 用户登录
     */
    UserLoginResponse login(UserLoginRequest request);
    
    /**
     * 根据用户名获取用户信息
     */
    Object getUserByUsername(String username);
}
