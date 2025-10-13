package com.company.benefit.user.application.service.impl;

import com.company.benefit.shared.dubbo.UserDubboService;
import com.company.benefit.shared.dto.UserLoginRequest;
import com.company.benefit.shared.dto.UserLoginResponse;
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
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = UserDubboService.class)
@RequiredArgsConstructor
public class UserDubboServiceImpl implements UserDubboService {
    
    private final UserApplicationService userApplicationService;
    
    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("Dubbo调用用户登录: username={}, source={}", request.getUsername(), request.getSource());
        
        // 转换为内部DTO
        com.company.benefit.user.application.dto.UserLoginRequest internalRequest = 
            new com.company.benefit.user.application.dto.UserLoginRequest();
        internalRequest.setUsername(request.getUsername());
        internalRequest.setPassword(request.getPassword());
        internalRequest.setSource(request.getSource());
        
        // 调用内部服务
        com.company.benefit.user.application.dto.UserLoginResponse internalResponse = 
            userApplicationService.login(internalRequest);
        
        // 转换为共享DTO
        UserLoginResponse response = new UserLoginResponse();
        response.setToken(internalResponse.getAccessToken());
        response.setUsername(internalResponse.getUsername());
        response.setUserId(internalResponse.getUserId());
        response.setRole("user"); // 默认角色
        response.setSource(request.getSource());
        
        return response;
    }
    
    @Override
    public Object getUserByUsername(String username) {
        log.info("Dubbo调用获取用户信息: username={}", username);
        // TODO: 实现获取用户信息逻辑
        return null;
    }
}
