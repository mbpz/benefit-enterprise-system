package com.company.benefit.modules.auth.infrastructure.client;

import com.company.benefit.shared.dubbo.UserDubboService;
import com.company.benefit.shared.dto.UserLoginRequest;
import com.company.benefit.shared.dto.UserLoginResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 用户服务Dubbo客户端
 */
@Slf4j
@Component
public class UserDubboClient {
    
    @DubboReference
    private UserDubboService userDubboService;
    
    /**
     * 调用用户登录服务
     * @param request 登录请求
     * @return 登录响应
     */
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("调用用户服务登录: username={}", request.getUsername());
        return userDubboService.login(request);
    }
}
