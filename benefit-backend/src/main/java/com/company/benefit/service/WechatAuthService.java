package com.company.benefit.service;

import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;

public interface WechatAuthService {
    String getAuthUrl(String redirectUri);
    
    WxOAuth2UserInfo getUserInfo(String code);
    
    String getJsapiSignature(String url);
    
    // 添加缺失的方法
    String handleAuthCallback(String code, String state);
}
