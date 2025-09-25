package com.company.benefit.user.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.shared.exception.BusinessException;
import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;
import com.company.benefit.user.application.service.UserApplicationService;
import com.company.benefit.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserApplicationService userApplicationService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        log.info("用户登录请求: username={}", request.getUsername());
        
        UserLoginResponse response = userApplicationService.login(request);
        return ApiResponse.success(response);
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/{userId}")
    public ApiResponse<User> getUserInfo(@PathVariable Long userId) {
        log.info("获取用户信息请求: userId={}", userId);
        
        User user = userApplicationService.getUserById(userId);
        return ApiResponse.success(user);
    }
}
