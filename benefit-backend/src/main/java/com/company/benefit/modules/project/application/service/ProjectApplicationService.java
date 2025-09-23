package com.company.benefit.modules.project.application.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.project.application.dto.ProjectCreateRequest;
import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;
import com.company.benefit.modules.project.application.dto.ProjectUpdateRequest;
import com.company.benefit.modules.project.domain.entity.Project;

import java.util.List;

/**
 * 项目应用服务接口
 */
public interface ProjectApplicationService {
    
    /**
     * 创建项目
     * @param request 创建请求
     * @return 项目实体
     */
    Project createProject(ProjectCreateRequest request);
    
    /**
     * 更新项目
     * @param id 项目ID
     * @param request 更新请求
     * @return 项目实体
     */
    Project updateProject(Long id, ProjectUpdateRequest request);
    
    /**
     * 删除项目
     * @param id 项目ID
     */
    void deleteProject(Long id);
    
    /**
     * 根据ID获取项目
     * @param id 项目ID
     * @return 项目实体
     */
    Project getProjectById(Long id);
    
    /**
     * 根据名称获取项目
     * @param projectName 项目名称
     * @return 项目实体
     */
    Project getProjectByName(String projectName);
    
    /**
     * 获取项目列表（分页）
     * @param request 查询请求
     * @return 分页结果
     */
    Page<Project> getProjectList(ProjectQueryRequest request);
    
    /**
     * 获取所有项目
     * @return 项目列表
     */
    List<Project> getAllProjects();
    
    /**
     * 获取活跃项目
     * @return 活跃项目列表
     */
    List<Project> getActiveProjects();
    
    /**
     * 开始项目
     * @param id 项目ID
     */
    void startProject(Long id);
    
    /**
     * 结束项目
     * @param id 项目ID
     */
    void endProject(Long id);
    
    /**
     * 检查项目名称是否可用
     * @param projectName 项目名称
     * @param excludeId 排除的项目ID（更新时使用）
     * @return 是否可用
     */
    boolean isProjectNameAvailable(String projectName, Long excludeId);
    
    /**
     * 获取即将到期的项目
     * @return 即将到期的项目列表
     */
    List<Project> getProjectsNearExpiry();
}
