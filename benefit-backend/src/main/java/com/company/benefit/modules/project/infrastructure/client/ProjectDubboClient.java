package com.company.benefit.modules.project.infrastructure.client;

import com.company.benefit.shared.dubbo.ProjectDubboService;
import com.company.benefit.shared.dto.ProjectCreateRequest;
import com.company.benefit.shared.dto.ProjectQueryRequest;
import com.company.benefit.shared.dto.ProjectQueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 项目服务Dubbo客户端
 */
@Slf4j
@Component
public class ProjectDubboClient {
    
    @DubboReference
    private ProjectDubboService projectDubboService;
    
    /**
     * 调用项目查询服务
     */
    public ProjectQueryResponse queryProjects(ProjectQueryRequest request) {
        log.info("调用项目服务查询项目列表: {}", request);
        return projectDubboService.queryProjects(request);
    }
    
    /**
     * 调用项目创建服务
     */
    public Object createProject(ProjectCreateRequest request) {
        log.info("调用项目服务创建项目: {}", request);
        return projectDubboService.createProject(request);
    }
}
