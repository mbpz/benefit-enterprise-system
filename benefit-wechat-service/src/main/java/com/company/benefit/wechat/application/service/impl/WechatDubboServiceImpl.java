package com.company.benefit.wechat.application.service.impl;

import com.company.benefit.shared.dubbo.WechatDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * 微信服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = WechatDubboService.class)
@RequiredArgsConstructor
public class WechatDubboServiceImpl implements WechatDubboService {
    
    @Override
    public Object wechatAuth(String code) {
        log.info("Dubbo调用微信授权: code={}", code);
        // TODO: 实现微信授权逻辑
        return null;
    }
    
    @Override
    public Object getWechatUserInfo(String openId) {
        log.info("Dubbo调用获取微信用户信息: openId={}", openId);
        // TODO: 实现获取微信用户信息逻辑
        return null;
    }
}
