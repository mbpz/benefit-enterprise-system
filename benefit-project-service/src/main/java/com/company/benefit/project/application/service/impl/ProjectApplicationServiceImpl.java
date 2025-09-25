package com.company.benefit.project.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.project.application.service.ProjectApplicationService;
import com.company.benefit.project.domain.entity.Project;
import com.company.benefit.project.domain.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectApplicationServiceImpl implements ProjectApplicationService {
    
    private final ProjectRepository projectRepository;
    
    @Override
    public List<Project> getProjectList(String status, Long managerId, Integer pageNum, Integer pageSize) {
        log.info("获取项目列表: status={}, managerId={}, pageNum={}, pageSize={}", 
                status, managerId, pageNum, pageSize);
        
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        if (managerId != null) {
            queryWrapper.eq("manager_id", managerId);
        }
        
        queryWrapper.orderByDesc("created_at");
        
        Page<Project> page = new Page<>(pageNum, pageSize);
        Page<Project> result = projectRepository.selectPage(page, queryWrapper);
        
        log.info("获取项目列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Project getProjectById(Long projectId) {
        log.info("获取项目详情: projectId={}", projectId);
        
        Project project = projectRepository.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        log.info("获取项目详情成功: projectId={}, projectName={}", projectId, project.getProjectName());
        return project;
    }
    
    @Override
    @Transactional
    public Project createProject(Project project) {
        log.info("创建项目: {}", project.getProjectName());
        
        project.setStatus("active");
        project.setProgress(0);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        
        projectRepository.insert(project);
        
        log.info("创建项目成功: projectId={}, projectName={}", project.getId(), project.getProjectName());
        return project;
    }
    
    @Override
    @Transactional
    public Project updateProject(Project project) {
        log.info("更新项目: projectId={}, projectName={}", project.getId(), project.getProjectName());
        
        // 检查项目是否存在
        Project existingProject = projectRepository.selectById(project.getId());
        if (existingProject == null) {
            throw new RuntimeException("项目不存在");
        }
        
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.updateById(project);
        
        log.info("更新项目成功: projectId={}", project.getId());
        return project;
    }
    
    @Override
    @Transactional
    public void deleteProject(Long projectId) {
        log.info("删除项目: projectId={}", projectId);
        
        Project project = projectRepository.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        projectRepository.deleteById(projectId);
        
        log.info("删除项目成功: projectId={}", projectId);
    }
    
    @Override
    @Transactional
    public void updateProjectProgress(Long projectId, Integer progress) {
        log.info("更新项目进度: projectId={}, progress={}", projectId, progress);
        
        Project project = projectRepository.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        if (progress < 0 || progress > 100) {
            throw new RuntimeException("项目进度必须在0-100之间");
        }
        
        project.setProgress(progress);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.updateById(project);
        
        log.info("更新项目进度成功: projectId={}, progress={}", projectId, progress);
    }
    
    @Override
    @Transactional
    public void completeProject(Long projectId) {
        log.info("完成项目: projectId={}", projectId);
        
        Project project = projectRepository.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        project.setStatus("completed");
        project.setProgress(100);
        project.setEndTime(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.updateById(project);
        
        log.info("完成项目成功: projectId={}", projectId);
    }
}
