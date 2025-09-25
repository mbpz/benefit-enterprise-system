package com.company.benefit.modules.user.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端用户信息更新请求
 */
@Data
public class MallUserUpdateRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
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
}
