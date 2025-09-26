package com.company.benefit.modules.project.application.dto;

import lombok.Data;

import javax.validation.constraints.Min;

/**
 * 项目查询请求
 */
@Data
public class ProjectQueryRequest {
    
    /**
     * 项目名称（模糊查询）
     */
    private String projectName;
    
    /**
     * 状态: 0-下线, 1-上线, 2-已结束
     */
    private Integer status;
    
    /**
     * 页码
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 10;
}
