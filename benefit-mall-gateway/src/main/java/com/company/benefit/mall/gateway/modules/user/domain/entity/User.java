package com.company.benefit.mall.gateway.modules.user.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户领域实体
 */
@Data
public class User {
    
    private Long id;
    
    private String username;
    
    private String nickname;
    
    private String avatar;
    
    private String phone;
    
    private String email;
    
    private Integer gender; // 0:未知, 1:男, 2:女
    
    private String birthday;
    
    private String city;
    
    private String province;
    
    private Integer status; // 0:禁用, 1:启用
    
    private Integer level; // 用户等级
    
    private Integer points; // 积分
    
    private LocalDateTime lastLoginTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 判断用户是否启用
     */
    public boolean isEnabled() {
        return status != null && status == 1;
    }
    
    /**
     * 判断用户是否为VIP
     */
    public boolean isVip() {
        return level != null && level >= 3;
    }
    
    /**
     * 增加积分
     */
    public void addPoints(Integer points) {
        if (points != null && points > 0) {
            this.points = (this.points != null ? this.points : 0) + points;
        }
    }
    
    /**
     * 消费积分
     */
    public boolean consumePoints(Integer points) {
        if (points != null && points > 0 && this.points != null && this.points >= points) {
            this.points -= points;
            return true;
        }
        return false;
    }
    
    /**
     * 更新最后登录时间
     */
    public void updateLastLoginTime() {
        this.lastLoginTime = LocalDateTime.now();
    }
    
    /**
     * 获取用户显示名称
     */
    public String getDisplayName() {
        if (nickname != null && !nickname.trim().isEmpty()) {
            return nickname;
        }
        if (username != null && !username.trim().isEmpty()) {
            return username;
        }
        return "用户" + id;
    }
    
    /**
     * 获取用户等级名称
     */
    public String getLevelName() {
        if (level == null) {
            return "普通用户";
        }
        switch (level) {
            case 1: return "铜牌用户";
            case 2: return "银牌用户";
            case 3: return "金牌用户";
            case 4: return "钻石用户";
            default: return "普通用户";
        }
    }
}
