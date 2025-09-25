package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 商城端微信授权请求
 */
@Data
public class MallWechatAuthRequest {
    
    /**
     * 微信授权码
     */
    @NotBlank(message = "微信授权码不能为空")
    private String code;
    
    /**
     * 微信授权状态（可选）
     */
    private String state;
}
