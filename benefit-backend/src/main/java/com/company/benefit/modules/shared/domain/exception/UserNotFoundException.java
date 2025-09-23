package com.company.benefit.modules.shared.domain.exception;

/**
 * 用户不存在异常
 */
public class UserNotFoundException extends BusinessException {
    
    public UserNotFoundException(String message) {
        super(404, message);
    }
    
    public UserNotFoundException(String username, String message) {
        super(404, "用户不存在: " + username + ", " + message);
    }
}
