package com.company.benefit.modules.project.application.service;

import com.company.benefit.modules.project.application.dto.ProjectCreateRequest;
import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;

/**
 * 项目应用服务接口
 */
public interface ProjectApplicationService {
    
    /**
     * 查询项目列表
     */
    Object queryProjects(ProjectQueryRequest request);
    
    /**
     * 创建项目
     */
    Object createProject(ProjectCreateRequest request);
}
