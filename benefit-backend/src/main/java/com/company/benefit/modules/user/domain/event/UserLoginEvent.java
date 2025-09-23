package com.company.benefit.modules.user.domain.event;

import com.company.benefit.modules.shared.domain.event.DomainEvent;
import com.company.benefit.modules.user.domain.entity.AdminUser;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户登录事件
 */
@Data
public class UserLoginEvent implements DomainEvent {
    
    private String eventId;
    private String eventType;
    private LocalDateTime occurredOn;
    private int version;
    
    private String username;
    private String loginIp;
    private String userAgent;
    
    public UserLoginEvent(AdminUser user, String loginIp, String userAgent) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "UserLoginEvent";
        this.occurredOn = LocalDateTime.now();
        this.version = 1;
        
        this.username = user.getUsername();
        this.loginIp = loginIp;
        this.userAgent = userAgent;
    }
    
    @Override
    public String getEventId() {
        return eventId;
    }
    
    @Override
    public String getEventType() {
        return eventType;
    }
    
    @Override
    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
    
    @Override
    public int getVersion() {
        return version;
    }
}
