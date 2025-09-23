package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员实体
 */
@Data
@TableName("admin_user")
public class AdminUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username; // 登录账号
    private String password; // 加密后的密码
    @TableField("real_name")
    private String realName; // 真实姓名
    private String role; // 角色（ADMIN, OPERATOR）
    private Integer status; // 状态：0-禁用，1-启用
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
