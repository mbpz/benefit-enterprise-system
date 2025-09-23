package com.company.benefit.modules.user.application.dto;

import com.company.benefit.modules.user.domain.entity.AdminUser;
import lombok.Data;

/**
 * 登录结果DTO
 */
@Data
public class LoginResult {
    
    private String token;
    
    private AdminUser user;
    
    private Long expiresIn;
    
    public LoginResult(String token, AdminUser user, Long expiresIn) {
        this.token = token;
        this.user = user;
        this.expiresIn = expiresIn;
    }
}
