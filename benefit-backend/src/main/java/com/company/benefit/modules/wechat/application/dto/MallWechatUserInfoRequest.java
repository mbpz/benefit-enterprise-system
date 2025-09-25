package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端微信用户信息请求
 */
@Data
public class MallWechatUserInfoRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
