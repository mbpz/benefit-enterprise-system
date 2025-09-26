package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.ProjectCreateRequest;
import com.company.benefit.shared.dto.ProjectQueryRequest;
import com.company.benefit.shared.dto.ProjectQueryResponse;

/**
 * 项目服务Dubbo接口
 */
public interface ProjectDubboService {
    
    /**
     * 创建项目
     */
    Object createProject(ProjectCreateRequest request);
    
    /**
     * 查询项目列表
     */
    ProjectQueryResponse queryProjects(ProjectQueryRequest request);
    
    /**
     * 根据ID获取项目详情
     */
    Object getProjectById(Long projectId);
}
