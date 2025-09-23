package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.BenefitProject;
import com.company.benefit.repository.BenefitProjectRepository;
import com.company.benefit.service.BenefitProjectService;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 福利项目服务实现（完善版）
 */
@Service
@RequiredArgsConstructor
public class BenefitProjectServiceImpl implements BenefitProjectService {

    private final BenefitProjectRepository benefitProjectRepository;
    private final RedisUtil redisUtil;

    @Override
    @Transactional
    public BenefitProject createProject(BenefitProject project) {
        // 1. 验证时间范围
        validateTimeRange(project);
        
        // 2. 验证项目名称唯一性
        validateProjectNameUnique(null, project.getProjectName());
        
        benefitProjectRepository.insert(project);
        
        // 3. 缓存项目信息
        redisUtil.set("project:info:" + project.getId(), project, 3600);
        
        return project;
    }

    @Override
    @Transactional
    public BenefitProject updateProject(BenefitProject project) {
        return updateProject(project.getId(), project);
    }

    @Transactional
    public BenefitProject updateProject(Long id, BenefitProject project) {
        BenefitProject existingProject = benefitProjectRepository.selectById(id);
        if (existingProject == null) {
            throw new BusinessException("项目不存在");
        }
        
        // 1. 如果项目已上线，不允许修改核心信息
        if (existingProject.getStatus() == 1) {
            throw new BusinessException("已上线项目不允许修改");
        }
        
        // 2. 验证时间范围
        validateTimeRange(project);
        
        // 3. 验证项目名称唯一性
        validateProjectNameUnique(id, project.getProjectName());
        
        project.setId(id);
        benefitProjectRepository.updateById(project);
        
        // 4. 更新缓存
        redisUtil.set("project:info:" + id, project, 3600);
        
        return project;
    }


    @Transactional
    public void toggleProjectStatus(Long id, Integer status) {
        BenefitProject project = benefitProjectRepository.selectById(id);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        
        // 1. 上线前检查
        if (status == 1) {
            // 检查时间是否有效
            if (LocalDateTime.now().isAfter(project.getEndTime())) {
                throw new BusinessException("项目结束时间已过期");
            }
            
            // 检查是否有重叠的活跃项目
            if (hasOverlappingActiveProjects(project)) {
                throw new BusinessException("存在时间重叠的活跃项目");
            }
            
            // 预热项目缓存
            redisUtil.set("project:info:" + id, project, 3600);
        }
        
        project.setStatus(status);
        benefitProjectRepository.updateById(project);
    }

    /**
     * 验证项目时间范围
     */
    private void validateTimeRange(BenefitProject project) {
        if (project.getStartTime() == null || project.getEndTime() == null) {
            throw new BusinessException("开始时间和结束时间不能为空");
        }
        
        if (project.getStartTime().isAfter(project.getEndTime())) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        
        if (project.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("结束时间不能早于当前时间");
        }
    }

    /**
     * 验证项目名称唯一性
     */
    private void validateProjectNameUnique(Long excludeId, String projectName) {
        QueryWrapper<BenefitProject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_name", projectName);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        
        long count = benefitProjectRepository.count(queryWrapper);
        if (count > 0) {
            throw new BusinessException("项目名称已存在");
        }
    }

    /**
     * 检查是否有重叠的活跃项目
     */
    private boolean hasOverlappingActiveProjects(BenefitProject project) {
        QueryWrapper<BenefitProject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1) // 只查询已上线项目
            .and(wrapper -> wrapper
                .between("start_time", project.getStartTime(), project.getEndTime())
                .or()
                .between("end_time", project.getStartTime(), project.getEndTime())
                .or(wrapper2 -> wrapper2
                    .le("start_time", project.getStartTime())
                    .ge("end_time", project.getEndTime())
                )
            );
        
        return benefitProjectRepository.count(queryWrapper) > 0;
    }

    @Override
    public List<BenefitProject> getAllProjects() {
        return benefitProjectRepository.selectList(null);
    }

    @Override
    public BenefitProject getProjectById(Long id) {
        return benefitProjectRepository.selectById(id);
    }

    @Override
    public void deleteProject(Long id) {
        benefitProjectRepository.deleteById(id);
        redisUtil.del("project:info:" + id);
    }

    @Override
    public List<BenefitProject> getActiveProjects() {
        QueryWrapper<BenefitProject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        return benefitProjectRepository.selectList(queryWrapper);
    }

    @Override
    public BenefitProject getProjectByName(String projectName) {
        QueryWrapper<BenefitProject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_name", projectName);
        return benefitProjectRepository.selectOne(queryWrapper);
    }

    @Override
    @Transactional
    public void startProject(Long projectId) {
        BenefitProject project = benefitProjectRepository.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        
        if (project.getStatus() == 1) {
            throw new BusinessException("项目已经启动");
        }
        
        project.setStatus(1);
        project.setStartTime(LocalDateTime.now());
        benefitProjectRepository.updateById(project);
        
        // 更新缓存
        redisUtil.set("project:info:" + projectId, project, 3600);
    }

    @Override
    @Transactional
    public void endProject(Long projectId) {
        BenefitProject project = benefitProjectRepository.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        
        if (project.getStatus() == 0) {
            throw new BusinessException("项目已经结束");
        }
        
        project.setStatus(0);
        project.setEndTime(LocalDateTime.now());
        benefitProjectRepository.updateById(project);
        
        // 更新缓存
        redisUtil.set("project:info:" + projectId, project, 3600);
    }

}