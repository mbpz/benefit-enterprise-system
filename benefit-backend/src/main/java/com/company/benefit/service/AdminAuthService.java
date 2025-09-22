package com.company.benefit.service;

import com.company.benefit.model.AdminUser;
import com.company.benefit.model.LoginResult;

/**
 * 管理员认证服务
 */
public interface AdminAuthService {
    
    /**
     * 管理员登录
     */
    LoginResult login(String username, String password);
    
    /**
     * 验证token
     */
    AdminUser validateToken(String token);
    
    /**
     * 用户登出
     */
    void logout(String token);
}
