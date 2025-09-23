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
    @GetMapping
    public ApiResponse<List<BenefitProject>> getAllProjects() {
        return ApiResponse.success(benefitProjectService.getAllProjects());
    }

    /**
     * 获取活跃项目
     */
    @GetMapping("/active")
    public ApiResponse<List<BenefitProject>> getActiveProjects() {
        return ApiResponse.success(benefitProjectService.getActiveProjects());
    }

    /**
     * 根据ID获取项目详情
     */
    @GetMapping("/{id}")
    public ApiResponse<BenefitProject> getProjectById(@PathVariable Long id) {
        BenefitProject project = benefitProjectService.getProjectById(id);
        if (project == null) {
            return ApiResponse.error("项目不存在");
        }
        return ApiResponse.success(project);
    }

    /**
     * 根据名称获取项目
     */
    @GetMapping("/name/{projectName}")
    public ApiResponse<BenefitProject> getProjectByName(@PathVariable String projectName) {
        BenefitProject project = benefitProjectService.getProjectByName(projectName);
        if (project == null) {
            return ApiResponse.error("项目不存在");
        }
        return ApiResponse.success(project);
    }

    /**
     * 创建项目
     */
    @PostMapping
    public ApiResponse<BenefitProject> createProject(@RequestBody BenefitProject project) {
        return ApiResponse.success(benefitProjectService.createProject(project));
    }

    /**
     * 更新项目
     */
    @PutMapping("/{id}")
    public ApiResponse<BenefitProject> updateProject(
            @PathVariable Long id, 
            @RequestBody BenefitProject project) {
        project.setId(id);
        return ApiResponse.success(benefitProjectService.updateProject(project));
    }

    /**
     * 删除项目
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        benefitProjectService.deleteProject(id);
        return ApiResponse.success();
    }

    /**
     * 启动项目
     */
    @PostMapping("/{id}/start")
    public ApiResponse<Void> startProject(@PathVariable Long id) {
        benefitProjectService.startProject(id);
        return ApiResponse.success();
    }

    /**
     * 结束项目
     */
    @PostMapping("/{id}/end")
    public ApiResponse<Void> endProject(@PathVariable Long id) {
        benefitProjectService.endProject(id);
        return ApiResponse.success();
    }
}
