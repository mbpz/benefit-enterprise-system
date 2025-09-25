package com.company.benefit.wechat.application.service.impl;

import com.company.benefit.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.wechat.application.dto.WechatAuthResponse;
import com.company.benefit.wechat.application.service.WechatApplicationService;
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
@DubboService
@RequiredArgsConstructor
public class WechatDubboServiceImpl implements WechatDubboService {
    
    private final WechatApplicationService wechatApplicationService;
    
    @Override
    public WechatAuthResponse auth(WechatAuthRequest request) {
        log.info("Dubbo调用微信授权: code={}", request.getCode());
        return wechatApplicationService.auth(request);
    }
    
    @Override
    public Object getWechatUserInfo(String openid) {
        log.info("Dubbo调用获取微信用户信息: openid={}", openid);
        // TODO: 实现获取微信用户信息逻辑
        return null;
    }
    
    @Override
    public boolean sendMessage(String openid, String message) {
        log.info("Dubbo调用发送微信消息: openid={}, message={}", openid, message);
        // TODO: 实现发送微信消息逻辑
        return true;
    }
}
