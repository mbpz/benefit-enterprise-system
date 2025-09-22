package com.company.benefit.controller;

import com.company.benefit.model.AdminUser;
import com.company.benefit.model.LoginRequest;
import com.company.benefit.model.LoginResult;
import com.company.benefit.service.AdminAuthService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 管理员认证控制器
 */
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
        LoginResult result = adminAuthService.login(request.getUsername(), request.getPassword());
        return ApiResponse.success(result);
    }

    /**
     * 获取管理员信息
     */
    @GetMapping("/info")
    public ApiResponse<AdminUser> getInfo(@RequestHeader("Authorization") String token) {
        String authToken = token.replace("Bearer ", "");
        AdminUser user = adminAuthService.validateToken(authToken);
        if (user == null) {
            return ApiResponse.error("登录已过期");
        }
        return ApiResponse.success(user);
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


