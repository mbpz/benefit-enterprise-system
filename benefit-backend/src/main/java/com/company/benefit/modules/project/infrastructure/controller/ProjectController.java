package com.company.benefit.modules.project.infrastructure.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.project.application.dto.ProjectCreateRequest;
import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;
import com.company.benefit.modules.project.application.dto.ProjectUpdateRequest;
import com.company.benefit.modules.project.application.service.ProjectApplicationService;
import com.company.benefit.modules.project.domain.entity.Project;
import com.company.benefit.modules.shared.application.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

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
     * 创建项目
     */
    @PostMapping("/create")
    public ApiResponse<Project> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        log.info("创建项目请求: {}", request.getProjectName());
        try {
            Project project = projectApplicationService.createProject(request);
            return ApiResponse.success(project);
        } catch (Exception e) {
            log.error("创建项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新项目
     */
    @PostMapping("/update")
    public ApiResponse<Project> updateProject(@Valid @RequestBody ProjectUpdateRequest request) {
        log.info("更新项目请求: ID={}", request.getId());
        try {
            Project project = projectApplicationService.updateProject(request.getId(), request);
            return ApiResponse.success(project);
        } catch (Exception e) {
            log.error("更新项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除项目
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteProject(@RequestBody ProjectDeleteRequest request) {
        log.info("删除项目请求: ID={}", request.getId());
        try {
            projectApplicationService.deleteProject(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取项目详情
     */
    @PostMapping("/detail")
    public ApiResponse<Project> getProjectById(@RequestBody ProjectDetailRequest request) {
        log.info("获取项目详情请求: ID={}", request.getId());
        try {
            Project project = projectApplicationService.getProjectById(request.getId());
            if (project == null) {
                return ApiResponse.error("项目不存在");
            }
            return ApiResponse.success(project);
        } catch (Exception e) {
            log.error("获取项目详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取项目详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据名称获取项目
     */
    @PostMapping("/by-name")
    public ApiResponse<Project> getProjectByName(@RequestBody ProjectByNameRequest request) {
        log.info("根据名称获取项目请求: {}", request.getProjectName());
        try {
            Project project = projectApplicationService.getProjectByName(request.getProjectName());
            if (project == null) {
                return ApiResponse.error("项目不存在");
            }
            return ApiResponse.success(project);
        } catch (Exception e) {
            log.error("根据名称获取项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("根据名称获取项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取项目列表（分页）
     */
    @PostMapping("/list")
    public ApiResponse<Page<Project>> getProjectList(@Valid @RequestBody ProjectQueryRequest request) {
        log.info("获取项目列表请求: {}", request);
        try {
            Page<Project> page = projectApplicationService.getProjectList(request);
            return ApiResponse.success(page);
        } catch (Exception e) {
            log.error("获取项目列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取项目列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有项目
     */
    @PostMapping("/all")
    public ApiResponse<List<Project>> getAllProjects() {
        log.info("获取所有项目请求");
        try {
            List<Project> projects = projectApplicationService.getAllProjects();
            return ApiResponse.success(projects);
        } catch (Exception e) {
            log.error("获取所有项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取所有项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取活跃项目
     */
    @PostMapping("/active")
    public ApiResponse<List<Project>> getActiveProjects() {
        log.info("获取活跃项目请求");
        try {
            List<Project> projects = projectApplicationService.getActiveProjects();
            return ApiResponse.success(projects);
        } catch (Exception e) {
            log.error("获取活跃项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取活跃项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 开始项目
     */
    @PostMapping("/start")
    public ApiResponse<Void> startProject(@RequestBody ProjectStartRequest request) {
        log.info("开始项目请求: ID={}", request.getId());
        try {
            projectApplicationService.startProject(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("开始项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("开始项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 结束项目
     */
    @PostMapping("/end")
    public ApiResponse<Void> endProject(@RequestBody ProjectEndRequest request) {
        log.info("结束项目请求: ID={}", request.getId());
        try {
            projectApplicationService.endProject(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("结束项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("结束项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查项目名称是否可用
     */
    @PostMapping("/check-name")
    public ApiResponse<Boolean> checkProjectName(@RequestBody ProjectNameCheckRequest request) {
        log.info("检查项目名称请求: {}", request.getProjectName());
        try {
            boolean available = projectApplicationService.isProjectNameAvailable(
                    request.getProjectName(), request.getExcludeId());
            return ApiResponse.success(available);
        } catch (Exception e) {
            log.error("检查项目名称失败: {}", e.getMessage(), e);
            return ApiResponse.error("检查项目名称失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取即将到期的项目
     */
    @PostMapping("/near-expiry")
    public ApiResponse<List<Project>> getProjectsNearExpiry() {
        log.info("获取即将到期项目请求");
        try {
            List<Project> projects = projectApplicationService.getProjectsNearExpiry();
            return ApiResponse.success(projects);
        } catch (Exception e) {
            log.error("获取即将到期项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取即将到期项目失败: " + e.getMessage());
        }
    }
    
    // 请求对象类
    public static class ProjectDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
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
    
    public static class ProjectStartRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ProjectEndRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ProjectNameCheckRequest {
        private String projectName;
        private Long excludeId;
        
        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }
        
        public Long getExcludeId() { return excludeId; }
        public void setExcludeId(Long excludeId) { this.excludeId = excludeId; }
    }
}
