package com.company.benefit.project.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.project.application.service.ProjectApplicationService;
import com.company.benefit.project.domain.entity.Project;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    
    private final ProjectApplicationService projectApplicationService;
    
    /**
     * 获取项目列表
     */
    @PostMapping("/list")
    public ApiResponse<List<Project>> getProjectList(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long managerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        log.info("获取项目列表请求: status={}, managerId={}, pageNum={}, pageSize={}", 
                status, managerId, pageNum, pageSize);
        
        List<Project> projects = projectApplicationService.getProjectList(status, managerId, pageNum, pageSize);
        return ApiResponse.success(projects);
    }
    
    /**
     * 获取项目详情
     */
    @GetMapping("/{projectId}")
    public ApiResponse<Project> getProjectDetail(@PathVariable Long projectId) {
        log.info("获取项目详情请求: projectId={}", projectId);
        
        Project project = projectApplicationService.getProjectById(projectId);
        return ApiResponse.success(project);
    }
    
    /**
     * 创建项目
     */
    @PostMapping
    public ApiResponse<Project> createProject(@RequestBody Project project) {
        log.info("创建项目请求: {}", project.getProjectName());
        
        Project createdProject = projectApplicationService.createProject(project);
        return ApiResponse.success(createdProject);
    }
    
    /**
     * 更新项目
     */
    @PutMapping("/{projectId}")
    public ApiResponse<Project> updateProject(@PathVariable Long projectId, @RequestBody Project project) {
        log.info("更新项目请求: projectId={}", projectId);
        
        project.setId(projectId);
        Project updatedProject = projectApplicationService.updateProject(project);
        return ApiResponse.success(updatedProject);
    }
    
    /**
     * 删除项目
     */
    @DeleteMapping("/{projectId}")
    public ApiResponse<Void> deleteProject(@PathVariable Long projectId) {
        log.info("删除项目请求: projectId={}", projectId);
        
        projectApplicationService.deleteProject(projectId);
        return ApiResponse.success();
    }
}
