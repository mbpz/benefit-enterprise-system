package com.company.benefit.modules.auth.infrastructure.client;

import com.company.benefit.shared.dubbo.UserDubboService;
import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 用户服务Dubbo客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserDubboClient {
    
    @DubboReference
    private UserDubboService userDubboService;
    
    /**
     * 调用用户服务登录
     */
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("调用用户服务登录: username={}", request.getUsername());
        return userDubboService.login(request);
    }
    
    /**
     * 获取用户信息
     */
    public Object getUserByUsername(String username) {
        log.info("调用用户服务获取用户信息: username={}", username);
        return userDubboService.getUserByUsername(username);
    }
}
