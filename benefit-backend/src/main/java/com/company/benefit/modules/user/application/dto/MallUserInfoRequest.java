package com.company.benefit.modules.user.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端用户信息请求
 */
@Data
public class MallUserInfoRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
