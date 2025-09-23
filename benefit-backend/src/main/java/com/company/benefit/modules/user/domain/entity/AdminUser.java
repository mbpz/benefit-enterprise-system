package com.company.benefit.modules.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 管理员用户实体
 * 领域实体，包含业务逻辑
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("admin_user")
public class AdminUser {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String email;
    
    private String phone;
    
    private Integer status;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 验证密码
     */
    public boolean validatePassword(String password) {
        return this.password != null && this.password.equals(password);
    }
    
    /**
     * 检查用户是否激活
     */
    public boolean isActive() {
        return status != null && status == 1;
    }
    
    /**
     * 激活用户
     */
    public void activate() {
        this.status = 1;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 停用用户
     */
    public void deactivate() {
        this.status = 0;
        this.updatedAt = LocalDateTime.now();
    }
}
