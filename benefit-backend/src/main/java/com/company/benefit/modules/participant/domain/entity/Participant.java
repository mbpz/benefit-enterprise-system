package com.company.benefit.modules.participant.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 参与者领域实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("participants")
public class Participant {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 项目ID
     */
    @TableField("project_id")
    private Long projectId;
    
    /**
     * 员工ID
     */
    @TableField("employee_id")
    private String employeeId;
    
    /**
     * 员工姓名
     */
    @TableField("employee_name")
    private String employeeName;
    
    /**
     * 部门
     */
    private String department;
    
    /**
     * 电话号码
     */
    private String phone;
    
    /**
     * 参与状态：0-未参与，1-已参与
     */
    private Integer status;
    
    /**
     * 参与时间
     */
    @TableField("join_time")
    private LocalDateTime joinTime;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 参与状态枚举
     */
    public enum ParticipantStatus {
        NOT_PARTICIPATED(0, "未参与"),
        PARTICIPATED(1, "已参与");
        
        private final Integer code;
        private final String description;
        
        ParticipantStatus(Integer code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static ParticipantStatus fromCode(Integer code) {
            for (ParticipantStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("无效的参与状态代码: " + code);
        }
    }
    
    /**
     * 检查是否可以参与
     */
    public boolean canParticipate() {
        return ParticipantStatus.NOT_PARTICIPATED.getCode().equals(this.status);
    }
    
    /**
     * 检查是否已参与
     */
    public boolean isParticipated() {
        return ParticipantStatus.PARTICIPATED.getCode().equals(this.status);
    }
    
    /**
     * 参与项目
     */
    public void participate() {
        if (!canParticipate()) {
            throw new IllegalStateException("该员工已经参与过此项目");
        }
        this.status = ParticipantStatus.PARTICIPATED.getCode();
        this.joinTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    /**
     * 取消参与
     */
    public void cancelParticipation() {
        if (!isParticipated()) {
            throw new IllegalStateException("该员工未参与此项目");
        }
        this.status = ParticipantStatus.NOT_PARTICIPATED.getCode();
        this.joinTime = null;
        this.updateTime = LocalDateTime.now();
    }
    
    /**
     * 验证参与者信息
     */
    public void validate() {
        if (this.projectId == null || this.projectId <= 0) {
            throw new IllegalArgumentException("项目ID不能为空且必须大于0");
        }
        if (this.employeeId == null || this.employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("员工ID不能为空");
        }
        if (this.employeeName == null || this.employeeName.trim().isEmpty()) {
            throw new IllegalArgumentException("员工姓名不能为空");
        }
        if (this.employeeName.length() > 50) {
            throw new IllegalArgumentException("员工姓名长度不能超过50个字符");
        }
        if (this.department != null && this.department.length() > 100) {
            throw new IllegalArgumentException("部门名称长度不能超过100个字符");
        }
        if (this.phone != null && !this.phone.matches("^1[3-9]\\d{9}$")) {
            throw new IllegalArgumentException("电话号码格式不正确");
        }
    }
    
    /**
     * 验证电话号码格式
     */
    public boolean isValidPhone() {
        return this.phone != null && this.phone.matches("^1[3-9]\\d{9}$");
    }
}
