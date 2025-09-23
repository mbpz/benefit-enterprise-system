package com.company.benefit.modules.project.domain.service.impl;

import com.company.benefit.modules.project.domain.entity.Project;
import com.company.benefit.modules.project.domain.service.ProjectDomainService;
import com.company.benefit.modules.shared.domain.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 项目领域服务实现
 */
@Slf4j
@Service
public class ProjectDomainServiceImpl implements ProjectDomainService {
    
    @Override
    public void validateProjectCreation(Project project) {
        log.debug("验证项目创建: {}", project.getProjectName());
        
        // 基本验证
        project.validate();
        
        // 验证项目名称唯一性
        validateProjectNameUnique(null, project.getProjectName());
        
        // 验证时间范围
        validateProjectTimeRange(project);
        
        log.debug("项目创建验证通过: {}", project.getProjectName());
    }
    
    @Override
    public void validateProjectUpdate(Project project) {
        log.debug("验证项目更新: {}", project.getProjectName());
        
        // 基本验证
        project.validate();
        
        // 验证项目名称唯一性
        validateProjectNameUnique(project.getId(), project.getProjectName());
        
        // 验证时间范围
        validateProjectTimeRange(project);
        
        log.debug("项目更新验证通过: {}", project.getProjectName());
    }
    
    @Override
    public void validateProjectNameUnique(Long projectId, String projectName) {
        if (projectName == null || projectName.trim().isEmpty()) {
            throw new BusinessException(400, "项目名称不能为空");
        }
        
        // 这里应该调用仓储层检查名称唯一性
        // 由于仓储层还未实现，暂时跳过实际检查
        log.debug("验证项目名称唯一性: {} (项目ID: {})", projectName, projectId);
    }
    
    @Override
    public void validateProjectTimeRange(Project project) {
        if (project.getStartTime() == null) {
            throw new BusinessException(400, "项目开始时间不能为空");
        }
        
        if (project.getEndTime() == null) {
            throw new BusinessException(400, "项目结束时间不能为空");
        }
        
        if (!project.getStartTime().isBefore(project.getEndTime())) {
            throw new BusinessException(400, "项目开始时间必须早于结束时间");
        }
        
        // 检查项目持续时间是否合理（至少1天，最多365天）
        long duration = calculateProjectDuration(project);
        if (duration < 1) {
            throw new BusinessException(400, "项目持续时间至少为1天");
        }
        if (duration > 365) {
            throw new BusinessException(400, "项目持续时间不能超过365天");
        }
        
        log.debug("项目时间范围验证通过: 开始时间={}, 结束时间={}, 持续时间={}天", 
                project.getStartTime(), project.getEndTime(), duration);
    }
    
    @Override
    public void validateProjectCanStart(Project project) {
        if (project == null) {
            throw new BusinessException(400, "项目不存在");
        }
        
        if (!project.canStart()) {
            throw new BusinessException(400, "项目无法开始，请检查项目状态和时间设置");
        }
        
        // 检查当前时间是否在项目时间范围内
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(project.getStartTime())) {
            throw new BusinessException(400, "项目尚未到开始时间");
        }
        
        if (now.isAfter(project.getEndTime())) {
            throw new BusinessException(400, "项目已超过结束时间");
        }
        
        log.debug("项目开始验证通过: {}", project.getProjectName());
    }
    
    @Override
    public void validateProjectCanEnd(Project project) {
        if (project == null) {
            throw new BusinessException(400, "项目不存在");
        }
        
        if (!project.canEnd()) {
            throw new BusinessException(400, "项目无法结束，请检查项目状态");
        }
        
        log.debug("项目结束验证通过: {}", project.getProjectName());
    }
    
    @Override
    public void validateProjectTimeConflict(Project project, List<Project> existingProjects) {
        if (existingProjects == null || existingProjects.isEmpty()) {
            return;
        }
        
        for (Project existingProject : existingProjects) {
            if (project.getId() != null && project.getId().equals(existingProject.getId())) {
                continue; // 跳过自己
            }
            
            // 检查时间重叠
            if (isTimeOverlap(project, existingProject)) {
                throw new BusinessException(400, 
                    String.format("项目时间与现有项目'%s'冲突", existingProject.getProjectName()));
            }
        }
        
        log.debug("项目时间冲突验证通过: {}", project.getProjectName());
    }
    
    @Override
    public long calculateProjectDuration(Project project) {
        if (project.getStartTime() == null || project.getEndTime() == null) {
            return 0;
        }
        
        return ChronoUnit.DAYS.between(project.getStartTime(), project.getEndTime());
    }
    
    @Override
    public boolean isProjectNearExpiry(Project project) {
        if (project.getEndTime() == null) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);
        
        return project.getEndTime().isAfter(now) && project.getEndTime().isBefore(sevenDaysLater);
    }
    
    /**
     * 检查两个项目的时间是否重叠
     */
    private boolean isTimeOverlap(Project project1, Project project2) {
        if (project1.getStartTime() == null || project1.getEndTime() == null ||
            project2.getStartTime() == null || project2.getEndTime() == null) {
            return false;
        }
        
        // 检查时间重叠：项目1的开始时间在项目2的时间范围内，或者项目1的结束时间在项目2的时间范围内
        return (project1.getStartTime().isBefore(project2.getEndTime()) && 
                project1.getEndTime().isAfter(project2.getStartTime()));
    }
}
