package com.company.benefit.modules.auth.application.dto;

import lombok.Data;

/**
 * 管理员登录响应
 */
@Data
public class AdminLoginResponse {
    
    private String token;
    private String username;
    private String role;
    private Long userId;
    
    public AdminLoginResponse(String token, String username, String role, Long userId) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.userId = userId;
    }
}
