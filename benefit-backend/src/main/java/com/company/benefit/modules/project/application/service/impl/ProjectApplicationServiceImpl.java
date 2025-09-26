package com.company.benefit.modules.project.application.service.impl;

import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;
import com.company.benefit.modules.project.application.service.ProjectApplicationService;
import com.company.benefit.modules.project.infrastructure.client.ProjectDubboClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 项目应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectApplicationServiceImpl implements ProjectApplicationService {
    
    private final ProjectDubboClient projectDubboClient;
    
    @Override
    public Object queryProjects(ProjectQueryRequest request) {
        log.info("查询项目列表: {}", request);
        
        try {
            // 转换为共享DTO
            com.company.benefit.shared.dto.ProjectQueryRequest sharedRequest = new com.company.benefit.shared.dto.ProjectQueryRequest();
            sharedRequest.setCreatorId(null); // 管理端查询，不需要创建人ID
            sharedRequest.setStatus(request.getStatus());
            sharedRequest.setPageNum(request.getPageNum());
            sharedRequest.setPageSize(request.getPageSize());
            
            // 调用项目服务
            return projectDubboClient.queryProjects(sharedRequest);
        } catch (Exception e) {
            log.error("查询项目列表失败: {}", e.getMessage(), e);
            // 返回空结果
            com.company.benefit.shared.dto.ProjectQueryResponse response = new com.company.benefit.shared.dto.ProjectQueryResponse();
            response.setProjects(java.util.Collections.emptyList());
            response.setTotal(0L);
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            return response;
        }
    }
}
