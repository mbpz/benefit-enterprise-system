package com.company.benefit.shared.dto;

import lombok.Data;

/**
 * 用户登录响应
 */
@Data
public class UserLoginResponse {
    
    /**
     * 访问令牌
     */
    private String token;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户角色
     */
    private String role;
    
    /**
     * 登录来源
     */
    private String source;
}
