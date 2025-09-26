package com.company.benefit.modules.auth.application.service.impl;

import com.company.benefit.modules.auth.application.dto.AdminLoginRequest;
import com.company.benefit.modules.auth.application.dto.AdminLoginResponse;
import com.company.benefit.modules.auth.application.service.AdminAuthService;
import com.company.benefit.modules.auth.infrastructure.client.UserDubboClient;
import com.company.benefit.shared.dto.UserLoginRequest;
import com.company.benefit.shared.dto.UserLoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 管理端认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {
    
    private final UserDubboClient userDubboClient;
    
    @Override
    public AdminLoginResponse login(AdminLoginRequest request) {
        log.info("管理员登录: username={}", request.getUsername());
        
        // 构建用户登录请求
        UserLoginRequest userLoginRequest = new UserLoginRequest();
        userLoginRequest.setUsername(request.getUsername());
        userLoginRequest.setPassword(request.getPassword());
        userLoginRequest.setSource("admin"); // 标识为管理端登录
        
        // 调用用户服务
        UserLoginResponse userResponse = userDubboClient.login(userLoginRequest);
        
        // 转换为管理员登录响应
        return new AdminLoginResponse(
            userResponse.getToken(),
            userResponse.getUsername(),
            "admin",
            userResponse.getUserId()
        );
    }
}