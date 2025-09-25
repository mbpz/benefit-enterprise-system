package com.company.benefit.user.application.service.impl;

import com.company.benefit.shared.dubbo.UserDubboService;
import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;
import com.company.benefit.user.application.service.UserApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * 用户服务Dubbo实现
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class UserDubboServiceImpl implements UserDubboService {
    
    private final UserApplicationService userApplicationService;
    
    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("Dubbo调用用户登录: username={}", request.getUsername());
        return userApplicationService.login(request);
    }
    
    @Override
    public Object getUserByUsername(String username) {
        log.info("Dubbo调用获取用户信息: username={}", username);
        // TODO: 实现获取用户信息逻辑
        return null;
    }
}
