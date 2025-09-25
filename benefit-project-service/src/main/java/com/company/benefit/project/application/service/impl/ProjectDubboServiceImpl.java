package com.company.benefit.project.application.service.impl;

import com.company.benefit.project.application.dto.ProjectCreateRequest;
import com.company.benefit.project.application.dto.ProjectQueryRequest;
import com.company.benefit.project.application.service.ProjectApplicationService;
import com.company.benefit.project.domain.entity.Project;
import com.company.benefit.shared.dubbo.ProjectDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目服务Dubbo实现
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class ProjectDubboServiceImpl implements ProjectDubboService {
    
    private final ProjectApplicationService projectApplicationService;
    
    @Override
    public Project createProject(ProjectCreateRequest request) {
        log.info("Dubbo调用创建项目: name={}", request.getName());
        return projectApplicationService.createProject(request);
    }
    
    @Override
    public List<Project> getProjectList(ProjectQueryRequest request) {
        log.info("Dubbo调用获取项目列表: userId={}", request.getUserId());
        return projectApplicationService.getProjectList(request);
    }
    
    @Override
    public Project getProjectById(Long id) {
        log.info("Dubbo调用获取项目详情: id={}", id);
        return projectApplicationService.getProjectById(id);
    }
    
    @Override
    public boolean updateProjectStatus(Long projectId, Integer status) {
        log.info("Dubbo调用更新项目状态: projectId={}, status={}", projectId, status);
        // TODO: 实现更新项目状态逻辑
        return true;
    }
}
