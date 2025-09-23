package com.company.benefit.modules.wechat.application.service;

import com.company.benefit.modules.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.modules.wechat.application.dto.WechatPayRequest;
import com.company.benefit.modules.wechat.domain.entity.WechatUser;

import java.util.Map;

/**
 * 微信应用服务接口
 */
public interface WechatApplicationService {
    
    /**
     * 获取微信授权URL
     */
    String getAuthUrl(String redirectUri);
    
    /**
     * 处理微信授权回调
     */
    WechatUser handleAuthCallback(WechatAuthRequest request);
    
    /**
     * 获取JSAPI签名
     */
    Map<String, String> getJsapiSignature(String url);
    
    /**
     * 创建微信支付订单
     */
    Map<String, String> createPayOrder(WechatPayRequest request);
    
    /**
     * 处理支付结果通知
     */
    void handlePayNotify(String xmlData);
}
