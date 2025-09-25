package com.company.benefit.modules.auth.application.service.impl;

import com.company.benefit.modules.auth.application.dto.AdminLoginRequest;
import com.company.benefit.modules.auth.application.dto.AdminLoginResponse;
import com.company.benefit.modules.auth.application.service.AdminAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 管理端认证服务实现
 */
@Slf4j
@Service
public class AdminAuthServiceImpl implements AdminAuthService {
    
    @Override
    public AdminLoginResponse login(AdminLoginRequest request) {
        log.info("管理员登录: username={}", request.getUsername());
        
        // TODO: 实现管理员登录逻辑
        // 暂时返回模拟数据
        return new AdminLoginResponse(
            "mock-token",
            request.getUsername(),
            "admin",
            1L
        );
    }
}
