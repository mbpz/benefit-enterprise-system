package com.company.benefit.wechat.application.dto;

import lombok.Data;

/**
 * 微信授权响应
 */
@Data
public class WechatAuthResponse {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 微信OpenID
     */
    private String openId;
    
    /**
     * 微信UnionID
     */
    private String unionId;
    
    /**
     * 访问令牌
     */
    private String accessToken;
    
    /**
     * 令牌类型
     */
    private String tokenType = "Bearer";
    
    /**
     * 过期时间（秒）
     */
    private Long expiresIn;
    
    /**
     * 是否新用户
     */
    private Boolean isNewUser;
}
