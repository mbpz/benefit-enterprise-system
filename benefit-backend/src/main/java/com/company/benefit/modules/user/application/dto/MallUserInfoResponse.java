package com.company.benefit.modules.user.application.dto;

import lombok.Data;

/**
 * 商城端用户信息响应
 */
@Data
public class MallUserInfoResponse {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 性别: male, female, unknown
     */
    private String gender;
    
    /**
     * 生日
     */
    private String birthday;
    
    /**
     * 注册时间
     */
    private String registerTime;
}
