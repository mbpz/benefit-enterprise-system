package com.company.benefit.project.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.project.domain.entity.Project;
import com.company.benefit.project.domain.repository.ProjectRepository;
import com.company.benefit.shared.dubbo.ProjectDubboService;
import com.company.benefit.shared.dto.ProjectCreateRequest;
import com.company.benefit.shared.dto.ProjectQueryRequest;
import com.company.benefit.shared.dto.ProjectQueryResponse;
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
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = ProjectDubboService.class)
@RequiredArgsConstructor
public class ProjectDubboServiceImpl implements ProjectDubboService {
    
    private final ProjectRepository projectRepository;
    
    @Override
    public Object createProject(ProjectCreateRequest request) {
        log.info("Dubbo调用创建项目: name={}", request.getProjectName());
        
        try {
            // 创建项目实体
            Project project = new Project();
            project.setProjectName(request.getProjectName());
            project.setDescription(request.getDescription());
            project.setStatus(1); // 1-上线
            // 解析时间格式 "yyyy-MM-dd HH:mm:ss"
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            project.setStartTime(java.time.LocalDateTime.parse(request.getStartTime(), formatter));
            project.setEndTime(java.time.LocalDateTime.parse(request.getEndTime(), formatter));
            project.setCreatedAt(java.time.LocalDateTime.now());
            project.setUpdatedAt(java.time.LocalDateTime.now());
            
            // 保存项目
            projectRepository.insert(project);
            
            log.info("创建项目成功: projectId={}, projectName={}", project.getId(), project.getProjectName());
            return project;
        } catch (Exception e) {
            log.error("创建项目失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建项目失败: " + e.getMessage());
        }
    }
    
    @Override
    public ProjectQueryResponse queryProjects(ProjectQueryRequest request) {
        log.info("Dubbo调用查询项目列表: {}", request);
        
        try {
            // 构建查询条件
            QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
            
            if (request.getStatus() != null) {
                queryWrapper.eq("status", request.getStatus());
            }
            
            // 按创建时间倒序排列
            queryWrapper.orderByDesc("created_at");
            
            // 分页查询
            Page<Project> page = new Page<>(request.getPageNum(), request.getPageSize());
            Page<Project> result = projectRepository.selectPage(page, queryWrapper);
            
            // 构建响应
            ProjectQueryResponse response = new ProjectQueryResponse();
            response.setProjects(new java.util.ArrayList<>(result.getRecords()));
            response.setTotal(result.getTotal());
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            
            log.info("查询项目列表成功: 共{}条记录", result.getTotal());
            return response;
        } catch (Exception e) {
            log.error("查询项目列表失败: {}", e.getMessage(), e);
            // 返回空结果而不是抛出异常
            ProjectQueryResponse response = new ProjectQueryResponse();
            response.setProjects(java.util.Collections.emptyList());
            response.setTotal(0L);
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            return response;
        }
    }
    
    @Override
    public Object getProjectById(Long projectId) {
        log.info("Dubbo调用获取项目详情: projectId={}", projectId);
        // TODO: 实现获取项目详情逻辑
        return null;
    }
}
