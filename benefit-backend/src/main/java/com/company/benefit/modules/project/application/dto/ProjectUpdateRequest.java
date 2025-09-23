package com.company.benefit.modules.project.application.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 项目更新请求DTO
 */
@Data
public class ProjectUpdateRequest {
    
    private Long id;
    
    @NotBlank(message = "项目名称不能为空")
    @Size(min = 2, max = 100, message = "项目名称长度在2-100个字符之间")
    private String projectName;
    
    @Size(max = 500, message = "项目描述长度不能超过500个字符")
    private String description;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    /**
     * 验证时间范围
     */
    public void validateTimeRange() {
        if (startTime != null && endTime != null && !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("开始时间必须早于结束时间");
        }
    }
}
