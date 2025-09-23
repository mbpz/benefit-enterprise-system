package com.company.benefit.modules.user.infrastructure.event;

import com.company.benefit.modules.user.domain.event.UserLoginEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 用户登录事件监听器
 */
@Slf4j
@Component
public class UserLoginEventListener {
    
    /**
     * 处理用户登录事件
     */
    @EventListener
    public void handleUserLogin(UserLoginEvent event) {
        log.info("处理用户登录事件: username={}, ip={}, userAgent={}", 
                event.getUsername(), event.getLoginIp(), event.getUserAgent());
        
        // 这里可以添加登录后的业务逻辑
        // 比如：记录登录日志、发送通知、更新统计信息等
        
        try {
            // 记录登录日志
            recordLoginLog(event);
            
            // 更新用户最后登录时间
            updateLastLoginTime(event);
            
            // 发送登录通知（如果需要）
            sendLoginNotification(event);
            
        } catch (Exception e) {
            log.error("处理用户登录事件失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 记录登录日志
     */
    private void recordLoginLog(UserLoginEvent event) {
        log.info("记录用户登录日志: username={}, ip={}, time={}", 
                event.getUsername(), event.getLoginIp(), event.getOccurredOn());
        
        // 这里可以保存到数据库或日志文件
        // 例如：保存到登录日志表
    }
    
    /**
     * 更新用户最后登录时间
     */
    private void updateLastLoginTime(UserLoginEvent event) {
        log.info("更新用户最后登录时间: username={}", event.getUsername());
        
        // 这里可以更新用户表中的最后登录时间字段
        // 例如：userService.updateLastLoginTime(event.getUsername(), event.getOccurredOn());
    }
    
    /**
     * 发送登录通知
     */
    private void sendLoginNotification(UserLoginEvent event) {
        log.info("发送用户登录通知: username={}", event.getUsername());
        
        // 这里可以发送邮件、短信或其他通知
        // 例如：发送登录成功邮件给用户
    }
}
