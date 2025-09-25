package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

/**
 * 商城端微信授权响应
 */
@Data
public class MallWechatAuthResponse {
    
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
     * 刷新令牌
     */
    private String refreshToken;
    
    /**
     * 令牌过期时间（秒）
     */
    private Integer expiresIn;
    
    /**
     * 是否新用户
     */
    private Boolean isNewUser;
}
