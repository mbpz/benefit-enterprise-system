package com.company.benefit.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目实体
 */
@Data
@TableName("projects")
public class Project {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 项目状态: active, inactive, completed, cancelled
     */
    private String status;
    
    /**
     * 项目开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 项目结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 项目负责人ID
     */
    private Long managerId;
    
    /**
     * 项目预算
     */
    private Double budget;
    
    /**
     * 项目进度 (0-100)
     */
    private Integer progress;
    
    /**
     * 项目标签
     */
    private String tags;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
