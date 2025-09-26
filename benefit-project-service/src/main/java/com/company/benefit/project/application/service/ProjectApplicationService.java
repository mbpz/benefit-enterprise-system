package com.company.benefit.project.application.service;

import com.company.benefit.project.domain.entity.Project;

import java.util.List;

/**
 * 项目应用服务
 */
public interface ProjectApplicationService {
    
    /**
     * 获取项目列表
     */
    List<Project> getProjectList(Integer status, Long managerId, Integer pageNum, Integer pageSize);
    
    /**
     * 根据ID获取项目
     */
    Project getProjectById(Long projectId);
    
    /**
     * 创建项目
     */
    Project createProject(Project project);
    
    /**
     * 更新项目
     */
    Project updateProject(Project project);
    
    /**
     * 删除项目
     */
    void deleteProject(Long projectId);
    
    /**
     * 更新项目进度
     */
    void updateProjectProgress(Long projectId, Integer progress);
    
    /**
     * 完成项目
     */
    void completeProject(Long projectId);
}
