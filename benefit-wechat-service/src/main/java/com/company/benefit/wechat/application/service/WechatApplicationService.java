package com.company.benefit.wechat.application.service;

import com.company.benefit.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.wechat.application.dto.WechatAuthResponse;
import com.company.benefit.wechat.application.dto.WechatPayRequest;
import com.company.benefit.wechat.application.dto.WechatPayResponse;

/**
 * 微信应用服务
 */
public interface WechatApplicationService {
    
    /**
     * 微信授权登录
     */
    WechatAuthResponse wechatLogin(WechatAuthRequest request);
    
    /**
     * 创建微信支付
     */
    WechatPayResponse createWechatPay(WechatPayRequest request);
    
    /**
     * 处理微信支付回调
     */
    void handleWechatPayNotify(String notifyData);
    
    /**
     * 查询微信支付状态
     */
    String queryWechatPayStatus(Long orderId);
    
    /**
     * 获取微信用户信息
     */
    Object getWechatUserInfo(String openId);
}
