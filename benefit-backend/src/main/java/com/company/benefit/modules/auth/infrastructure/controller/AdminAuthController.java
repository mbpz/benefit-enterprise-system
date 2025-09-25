package com.company.benefit.modules.auth.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.shared.util.JwtUtil;
import com.company.benefit.modules.auth.application.dto.AdminLoginRequest;
import com.company.benefit.modules.auth.application.dto.AdminLoginResponse;
import com.company.benefit.modules.auth.application.service.AdminAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 管理端认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {
    
    private final AdminAuthService adminAuthService;
    
    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ApiResponse<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        log.info("管理员登录请求: username={}", request.getUsername());
        
        AdminLoginResponse response = adminAuthService.login(request);
        return ApiResponse.success(response);
    }
    
    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        log.info("管理员登出请求");
        
        // TODO: 实现登出逻辑，如清除token等
        return ApiResponse.success();
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<Object> getCurrentUser() {
        log.info("获取当前用户信息");
        
        // TODO: 实现获取当前用户信息逻辑
        return ApiResponse.success();
    }
}
