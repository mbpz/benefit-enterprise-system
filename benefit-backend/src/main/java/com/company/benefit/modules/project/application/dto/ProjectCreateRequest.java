package com.company.benefit.modules.project.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 项目创建请求
 */
@Data
public class ProjectCreateRequest {
    
    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    private String projectName;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private String startTime;
    
    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private String endTime;
    
    /**
     * 分类ID列表
     */
    private List<Long> categoryIds;
}
