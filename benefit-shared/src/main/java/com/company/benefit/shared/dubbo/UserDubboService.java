package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.UserLoginRequest;
import com.company.benefit.shared.dto.UserLoginResponse;

/**
 * 用户服务Dubbo接口
 */
public interface UserDubboService {
    
    /**
     * 用户登录
     * @param request 登录请求
     * @return 登录响应
     */
    UserLoginResponse login(UserLoginRequest request);
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户信息
     */
    Object getUserByUsername(String username);
}
