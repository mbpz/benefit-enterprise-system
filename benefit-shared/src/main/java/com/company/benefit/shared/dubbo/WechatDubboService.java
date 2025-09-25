package com.company.benefit.shared.dubbo;

import com.company.benefit.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.wechat.application.dto.WechatAuthResponse;

/**
 * 微信服务Dubbo接口
 */
public interface WechatDubboService {
    
    /**
     * 微信授权登录
     */
    WechatAuthResponse auth(WechatAuthRequest request);
    
    /**
     * 获取微信用户信息
     */
    Object getWechatUserInfo(String openid);
    
    /**
     * 发送微信消息
     */
    boolean sendMessage(String openid, String message);
}
