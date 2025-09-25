package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

/**
 * 商城端微信用户信息响应
 */
@Data
public class MallWechatUserInfoResponse {
    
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
     * 微信昵称
     */
    private String nickname;
    
    /**
     * 微信头像
     */
    private String avatar;
    
    /**
     * 性别: 1-男, 2-女, 0-未知
     */
    private Integer gender;
    
    /**
     * 国家
     */
    private String country;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 语言
     */
    private String language;
}
