package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 微信授权请求
 */
@Data
public class WechatAuthRequest {
    
    @NotBlank(message = "授权码不能为空")
    private String code;
    
    private String state;
}
