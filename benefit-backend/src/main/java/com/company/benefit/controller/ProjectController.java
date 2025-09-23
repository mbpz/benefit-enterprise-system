package com.company.benefit.controller;

import com.company.benefit.model.BenefitProject;
import com.company.benefit.service.BenefitProjectService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 福利项目控制器
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final BenefitProjectService benefitProjectService;

    /**
     * 获取所有项目
     */
    @PostMapping("/list")
    public ApiResponse<List<BenefitProject>> getAllProjects() {
        return ApiResponse.success(benefitProjectService.getAllProjects());
    }

    /**
     * 获取活跃项目
     */
    @PostMapping("/active")
    public ApiResponse<List<BenefitProject>> getActiveProjects() {
        return ApiResponse.success(benefitProjectService.getActiveProjects());
    }

    /**
     * 根据ID获取项目详情
     */
    @PostMapping("/detail")
    public ApiResponse<BenefitProject> getProjectById(@RequestBody ProjectDetailRequest request) {
        BenefitProject project = benefitProjectService.getProjectById(request.getId());
        if (project == null) {
            return ApiResponse.error("项目不存在");
        }
        return ApiResponse.success(project);
    }

    /**
     * 根据名称获取项目
     */
    @PostMapping("/by-name")
    public ApiResponse<BenefitProject> getProjectByName(@RequestBody ProjectByNameRequest request) {
        BenefitProject project = benefitProjectService.getProjectByName(request.getProjectName());
        if (project == null) {
            return ApiResponse.error("项目不存在");
        }
        return ApiResponse.success(project);
    }

    /**
     * 创建项目
     */
    @PostMapping("/create")
    public ApiResponse<BenefitProject> createProject(@RequestBody BenefitProject project) {
        return ApiResponse.success(benefitProjectService.createProject(project));
    }

    /**
     * 更新项目
     */
    @PostMapping("/update")
    public ApiResponse<BenefitProject> updateProject(@RequestBody BenefitProject project) {
        return ApiResponse.success(benefitProjectService.updateProject(project));
    }

    /**
     * 删除项目
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteProject(@RequestBody ProjectDeleteRequest request) {
        benefitProjectService.deleteProject(request.getId());
        return ApiResponse.success();
    }

    /**
     * 启动项目
     */
    @PostMapping("/start")
    public ApiResponse<Void> startProject(@RequestBody ProjectActionRequest request) {
        benefitProjectService.startProject(request.getId());
        return ApiResponse.success();
    }

    /**
     * 结束项目
     */
    @PostMapping("/end")
    public ApiResponse<Void> endProject(@RequestBody ProjectActionRequest request) {
        benefitProjectService.endProject(request.getId());
        return ApiResponse.success();
    }

    // 请求对象类
    public static class ProjectDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }

    public static class ProjectByNameRequest {
        private String projectName;
        
        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }
    }

    public static class ProjectDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }

    public static class ProjectActionRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
