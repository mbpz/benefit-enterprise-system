package com.company.benefit.controller;

import com.company.benefit.model.AdminUser;
import com.company.benefit.model.LoginRequest;
import com.company.benefit.model.LoginResult;
import com.company.benefit.service.AdminAuthService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 管理员认证控制器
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
    public ApiResponse<LoginResult> login(@Valid @RequestBody LoginRequest request) {
        log.info("收到管理员登录请求: {}", request.getUsername());
        
        try {
            LoginResult result = adminAuthService.login(request.getUsername(), request.getPassword());
            log.info("管理员登录请求处理成功: {}", request.getUsername());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("管理员登录请求处理失败: {}, 错误: {}", request.getUsername(), e.getMessage());
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * 获取管理员信息（改为POST）
     */
    @PostMapping("/info")
    public ApiResponse<AdminUser> getInfo(@RequestBody AdminInfoRequest request) {
        String authToken = request.getToken().replace("Bearer ", "");
        AdminUser user = adminAuthService.validateToken(authToken);
        if (user == null) {
            return ApiResponse.error("登录已过期");
        }
        return ApiResponse.success(user);
    }

    // 请求对象类
    public static class AdminInfoRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String token) {
        String authToken = token.replace("Bearer ", "");
        adminAuthService.logout(authToken);
        return ApiResponse.success();
    }
}


