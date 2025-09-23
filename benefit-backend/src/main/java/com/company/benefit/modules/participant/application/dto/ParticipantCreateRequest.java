package com.company.benefit.modules.participant.application.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 参与者创建请求DTO
 */
@Data
public class ParticipantCreateRequest {
    
    @NotNull(message = "项目ID不能为空")
    @Positive(message = "项目ID必须是正数")
    private Long projectId;
    
    @NotBlank(message = "员工ID不能为空")
    @Size(min = 1, max = 50, message = "员工ID长度在1-50个字符之间")
    private String employeeId;
    
    @NotBlank(message = "员工姓名不能为空")
    @Size(min = 1, max = 50, message = "员工姓名长度在1-50个字符之间")
    private String employeeName;
    
    @Size(max = 100, message = "部门名称长度不能超过100个字符")
    private String department;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "电话号码格式不正确")
    private String phone;
}
