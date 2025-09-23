package com.company.benefit.modules.project.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 福利项目领域实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("benefit_project")
public class Project {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 项目名称
     */
    @TableField("project_name")
    private String projectName;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 项目状态：0-未开始，1-进行中，2-已结束
     */
    private Integer status;
    
    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 项目状态枚举
     */
    public enum ProjectStatus {
        NOT_STARTED(0, "未开始"),
        IN_PROGRESS(1, "进行中"),
        COMPLETED(2, "已结束");
        
        private final Integer code;
        private final String description;
        
        ProjectStatus(Integer code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static ProjectStatus fromCode(Integer code) {
            for (ProjectStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("无效的项目状态代码: " + code);
        }
    }
    
    /**
     * 检查项目是否可以开始
     */
    public boolean canStart() {
        return ProjectStatus.NOT_STARTED.getCode().equals(this.status) 
            && this.startTime != null 
            && this.endTime != null
            && this.startTime.isBefore(this.endTime);
    }
    
    /**
     * 检查项目是否可以结束
     */
    public boolean canEnd() {
        return ProjectStatus.IN_PROGRESS.getCode().equals(this.status);
    }
    
    /**
     * 检查项目是否已过期
     */
    public boolean isExpired() {
        return this.endTime != null && this.endTime.isBefore(LocalDateTime.now());
    }
    
    /**
     * 开始项目
     */
    public void start() {
        if (!canStart()) {
            throw new IllegalStateException("项目无法开始，请检查项目状态和时间设置");
        }
        this.status = ProjectStatus.IN_PROGRESS.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 结束项目
     */
    public void end() {
        if (!canEnd()) {
            throw new IllegalStateException("项目无法结束，请检查项目状态");
        }
        this.status = ProjectStatus.COMPLETED.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 验证项目基本信息
     */
    public void validate() {
        if (this.projectName == null || this.projectName.trim().isEmpty()) {
            throw new IllegalArgumentException("项目名称不能为空");
        }
        if (this.projectName.length() > 100) {
            throw new IllegalArgumentException("项目名称长度不能超过100个字符");
        }
        if (this.description != null && this.description.length() > 500) {
            throw new IllegalArgumentException("项目描述长度不能超过500个字符");
        }
        if (this.startTime != null && this.endTime != null && !this.startTime.isBefore(this.endTime)) {
            throw new IllegalArgumentException("开始时间必须早于结束时间");
        }
    }
}
