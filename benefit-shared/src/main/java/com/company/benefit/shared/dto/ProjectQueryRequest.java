package com.company.benefit.shared.dto;

import lombok.Data;

/**
 * 项目查询请求DTO
 */
@Data
public class ProjectQueryRequest {
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 项目状态
     */
    private Integer status;
    
    /**
     * 创建人ID
     */
    private Long creatorId;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 页大小
     */
    private Integer pageSize = 10;
}
