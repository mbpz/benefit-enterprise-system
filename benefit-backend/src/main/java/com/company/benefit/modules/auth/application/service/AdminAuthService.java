package com.company.benefit.modules.auth.application.service;

import com.company.benefit.modules.auth.application.dto.AdminLoginRequest;
import com.company.benefit.modules.auth.application.dto.AdminLoginResponse;

/**
 * 管理端认证服务接口
 */
public interface AdminAuthService {
    
    /**
     * 管理员登录
     */
    AdminLoginResponse login(AdminLoginRequest request);
}
