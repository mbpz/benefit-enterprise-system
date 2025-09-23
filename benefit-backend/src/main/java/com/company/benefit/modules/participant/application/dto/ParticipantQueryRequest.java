package com.company.benefit.modules.participant.application.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 参与者查询请求DTO
 */
@Data
public class ParticipantQueryRequest {
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 员工ID关键字
     */
    private String employeeIdKeyword;
    
    /**
     * 员工姓名关键字
     */
    private String employeeNameKeyword;
    
    /**
     * 部门关键字
     */
    private String departmentKeyword;
    
    /**
     * 参与状态：0-未参与，1-已参与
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
}
