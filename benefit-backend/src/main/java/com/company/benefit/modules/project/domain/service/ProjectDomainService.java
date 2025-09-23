package com.company.benefit.modules.project.domain.service;

import com.company.benefit.modules.project.domain.entity.Project;

import java.util.List;

/**
 * 项目领域服务接口
 */
public interface ProjectDomainService {
    
    /**
     * 验证项目创建
     * @param project 项目实体
     */
    void validateProjectCreation(Project project);
    
    /**
     * 验证项目更新
     * @param project 项目实体
     */
    void validateProjectUpdate(Project project);
    
    /**
     * 验证项目名称唯一性
     * @param projectId 项目ID（更新时传入，创建时为null）
     * @param projectName 项目名称
     */
    void validateProjectNameUnique(Long projectId, String projectName);
    
    /**
     * 验证项目时间范围
     * @param project 项目实体
     */
    void validateProjectTimeRange(Project project);
    
    /**
     * 检查项目是否可以开始
     * @param project 项目实体
     */
    void validateProjectCanStart(Project project);
    
    /**
     * 检查项目是否可以结束
     * @param project 项目实体
     */
    void validateProjectCanEnd(Project project);
    
    /**
     * 检查项目是否冲突（时间重叠）
     * @param project 项目实体
     * @param existingProjects 现有项目列表
     */
    void validateProjectTimeConflict(Project project, List<Project> existingProjects);
    
    /**
     * 计算项目持续时间（天）
     * @param project 项目实体
     * @return 持续时间
     */
    long calculateProjectDuration(Project project);
    
    /**
     * 检查项目是否即将到期（7天内）
     * @param project 项目实体
     * @return 是否即将到期
     */
    boolean isProjectNearExpiry(Project project);
}
