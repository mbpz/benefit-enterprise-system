package com.company.benefit.shared.dubbo;

import com.company.benefit.project.application.dto.ProjectCreateRequest;
import com.company.benefit.project.application.dto.ProjectQueryRequest;
import com.company.benefit.project.domain.entity.Project;

import java.util.List;

/**
 * 项目服务Dubbo接口
 */
public interface ProjectDubboService {
    
    /**
     * 创建项目
     */
    Project createProject(ProjectCreateRequest request);
    
    /**
     * 获取项目列表
     */
    List<Project> getProjectList(ProjectQueryRequest request);
    
    /**
     * 根据ID获取项目
     */
    Project getProjectById(Long id);
    
    /**
     * 更新项目状态
     */
    boolean updateProjectStatus(Long projectId, Integer status);
}
