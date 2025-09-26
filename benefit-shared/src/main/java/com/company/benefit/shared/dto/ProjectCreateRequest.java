package com.company.benefit.shared.dto;

import lombok.Data;

/**
 * 项目创建请求DTO
 */
@Data
public class ProjectCreateRequest {
    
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
    private Long creatorId;
}
