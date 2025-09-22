package com.company.benefit.model;

import lombok.Data;

@Data
public class LoginResult {
    private String token;
    private String username;
    private String role;
    private Long userId;
    private AdminUser user; // 管理员用户信息
    
    // 手动添加getter/setter方法以确保编译通过
    public AdminUser getUser() { return user; }
    public void setUser(AdminUser user) { this.user = user; }
}
