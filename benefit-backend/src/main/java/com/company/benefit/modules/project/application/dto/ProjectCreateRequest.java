package com.company.benefit.modules.project.application.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 项目创建请求DTO
 */
@Data
public class ProjectCreateRequest {
    
    @NotBlank(message = "项目名称不能为空")
    @Size(min = 2, max = 100, message = "项目名称长度在2-100个字符之间")
    private String projectName;
    
    @Size(max = 500, message = "项目描述长度不能超过500个字符")
    private String description;
    
    @NotNull(message = "开始时间不能为空")
    @Future(message = "开始时间必须是未来时间")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    @Future(message = "结束时间必须是未来时间")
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
