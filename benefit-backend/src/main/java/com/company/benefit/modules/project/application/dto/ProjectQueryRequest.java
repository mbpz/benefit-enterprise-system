package com.company.benefit.modules.project.application.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 项目查询请求DTO
 */
@Data
public class ProjectQueryRequest {
    
    /**
     * 项目名称关键字
     */
    private String keyword;
    
    /**
     * 项目状态：0-未开始，1-进行中，2-已结束
     */
    private Integer status;
    
    /**
     * 页码
     */
    @Min(value = 1, message = "页码不能小于1")
    private int pageNum = 1;
    
    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页数量不能小于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private int pageSize = 10;
    
    /**
     * 开始时间范围-开始
     */
    private String startTimeBegin;
    
    /**
     * 开始时间范围-结束
     */
    private String startTimeEnd;
    
    /**
     * 结束时间范围-开始
     */
    private String endTimeBegin;
    
    /**
     * 结束时间范围-结束
     */
    private String endTimeEnd;
}
