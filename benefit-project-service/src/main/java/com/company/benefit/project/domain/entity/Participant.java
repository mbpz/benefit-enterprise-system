package com.company.benefit.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目参与者实体
 */
@Data
@TableName("participants")
public class Participant {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户姓名
     */
    private String userName;
    
    /**
     * 用户邮箱
     */
    private String userEmail;
    
    /**
     * 用户手机号
     */
    private String userPhone;
    
    /**
     * 参与角色: manager, member, observer
     */
    private String role;
    
    /**
     * 参与状态: active, inactive, removed
     */
    private String status;
    
    /**
     * 加入时间
     */
    private LocalDateTime joinedAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
