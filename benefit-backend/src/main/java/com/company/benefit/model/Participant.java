package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("participants")
public class Participant {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long projectId;
    private String employeeId;
    private String employeeName;
    private String department;
    private String phone; // 电话号码
    private Integer status; // 0: 未参与, 1: 已参与
    private LocalDateTime joinTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 手动添加getter/setter方法以确保编译通过
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
