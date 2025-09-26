package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 项目创建请求DTO
 */
@Data
public class ProjectCreateRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 项目状态
     */
    private Integer status;
    
    /**
     * 创建人ID
     */
    private Long userId;
    
    /**
     * 开始时间
     */
    private String startTime;
    
    /**
     * 结束时间
     */
    private String endTime;
}
