package com.company.benefit.shared.dubbo;

/**
 * 微信服务Dubbo接口
 */
public interface WechatDubboService {
    
    /**
     * 微信授权登录
     */
    Object wechatAuth(String code);
    
    /**
     * 获取微信用户信息
     */
    Object getWechatUserInfo(String openId);
}
