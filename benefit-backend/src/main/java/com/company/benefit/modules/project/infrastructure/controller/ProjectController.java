package com.company.benefit.modules.project.infrastructure.controller;

import com.company.benefit.modules.project.application.dto.ProjectCreateRequest;
import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;
import com.company.benefit.modules.project.application.service.ProjectApplicationService;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 项目管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    
    private final ProjectApplicationService projectApplicationService;
    
    /**
     * 查询项目列表
     */
    @PostMapping("/list")
    public ApiResponse<Object> getProjectList(@Valid @RequestBody ProjectQueryRequest request) {
        log.info("查询项目列表请求: {}", request);
        try {
            Object result = projectApplicationService.queryProjects(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询项目列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询项目列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建项目
     */
    @PostMapping("/create")
    public ApiResponse<Object> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        log.info("创建项目请求: {}", request);
        try {
            Object result = projectApplicationService.createProject(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("创建项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建项目失败: " + e.getMessage());
        }
    }
}