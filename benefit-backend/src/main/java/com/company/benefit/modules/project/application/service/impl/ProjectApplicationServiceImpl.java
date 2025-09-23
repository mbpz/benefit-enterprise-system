package com.company.benefit.modules.project.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.project.application.dto.ProjectCreateRequest;
import com.company.benefit.modules.project.application.dto.ProjectQueryRequest;
import com.company.benefit.modules.project.application.dto.ProjectUpdateRequest;
import com.company.benefit.modules.project.application.service.ProjectApplicationService;
import com.company.benefit.modules.project.domain.entity.Project;
import com.company.benefit.modules.project.domain.service.ProjectDomainService;
import com.company.benefit.modules.shared.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 项目应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectApplicationServiceImpl implements ProjectApplicationService {
    
    private final ProjectDomainService projectDomainService;
    // TODO: 注入项目仓储接口
    // private final ProjectRepository projectRepository;
    
    @Override
    @Transactional
    public Project createProject(ProjectCreateRequest request) {
        log.info("创建项目: {}", request.getProjectName());
        
        // 验证请求参数
        request.validateTimeRange();
        
        // 创建项目实体
        Project project = new Project();
        project.setProjectName(request.getProjectName());
        project.setDescription(request.getDescription());
        project.setStartTime(request.getStartTime());
        project.setEndTime(request.getEndTime());
        project.setStatus(Project.ProjectStatus.NOT_STARTED.getCode());
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        
        // 领域服务验证
        projectDomainService.validateProjectCreation(project);
        
        // TODO: 保存到数据库
        // projectRepository.insert(project);
        
        log.info("项目创建成功: ID={}, 名称={}", project.getId(), project.getProjectName());
        return project;
    }
    
    @Override
    @Transactional
    public Project updateProject(Long id, ProjectUpdateRequest request) {
        log.info("更新项目: ID={}, 名称={}", id, request.getProjectName());
        
        // 验证请求参数
        request.validateTimeRange();
        
        // 获取现有项目
        Project project = getProjectById(id);
        if (project == null) {
            throw new BusinessException(404, "项目不存在");
        }
        
        // 更新项目信息
        project.setProjectName(request.getProjectName());
        project.setDescription(request.getDescription());
        if (request.getStartTime() != null) {
            project.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            project.setEndTime(request.getEndTime());
        }
        project.setUpdatedAt(LocalDateTime.now());
        
        // 领域服务验证
        projectDomainService.validateProjectUpdate(project);
        
        // TODO: 更新到数据库
        // projectRepository.updateById(project);
        
        log.info("项目更新成功: ID={}, 名称={}", project.getId(), project.getProjectName());
        return project;
    }
    
    @Override
    @Transactional
    public void deleteProject(Long id) {
        log.info("删除项目: ID={}", id);
        
        Project project = getProjectById(id);
        if (project == null) {
            throw new BusinessException(404, "项目不存在");
        }
        
        // TODO: 检查项目是否有关联的参与者
        // 如果有参与者，不允许删除
        
        // TODO: 删除项目
        // projectRepository.deleteById(id);
        
        log.info("项目删除成功: ID={}, 名称={}", project.getId(), project.getProjectName());
    }
    
    @Override
    public Project getProjectById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        // TODO: 从数据库查询
        // return projectRepository.selectById(id);
        
        // 临时返回null，实际应该从数据库查询
        log.debug("查询项目: ID={}", id);
        return null;
    }
    
    @Override
    public Project getProjectByName(String projectName) {
        if (!StringUtils.hasText(projectName)) {
            throw new BusinessException(400, "项目名称不能为空");
        }
        
        // TODO: 从数据库查询
        // QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("project_name", projectName);
        // return projectRepository.selectOne(queryWrapper);
        
        // 临时返回null，实际应该从数据库查询
        log.debug("根据名称查询项目: {}", projectName);
        return null;
    }
    
    @Override
    public Page<Project> getProjectList(ProjectQueryRequest request) {
        log.debug("查询项目列表: {}", request);
        
        // 构建查询条件
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(request.getKeyword())) {
            queryWrapper.like("project_name", request.getKeyword());
        }
        
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        if (StringUtils.hasText(request.getStartTimeBegin())) {
            LocalDateTime startTime = parseDateTime(request.getStartTimeBegin());
            queryWrapper.ge("start_time", startTime);
        }
        
        if (StringUtils.hasText(request.getStartTimeEnd())) {
            LocalDateTime startTime = parseDateTime(request.getStartTimeEnd());
            queryWrapper.le("start_time", startTime);
        }
        
        if (StringUtils.hasText(request.getEndTimeBegin())) {
            LocalDateTime endTime = parseDateTime(request.getEndTimeBegin());
            queryWrapper.ge("end_time", endTime);
        }
        
        if (StringUtils.hasText(request.getEndTimeEnd())) {
            LocalDateTime endTime = parseDateTime(request.getEndTimeEnd());
            queryWrapper.le("end_time", endTime);
        }
        
        queryWrapper.orderByDesc("created_at");
        
        // 创建分页对象
        Page<Project> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        // TODO: 执行分页查询
        // return projectRepository.selectPage(page, queryWrapper);
        
        // 临时返回空分页，实际应该从数据库查询
        log.debug("项目列表查询完成: 页码={}, 每页数量={}", request.getPageNum(), request.getPageSize());
        return page;
    }
    
    @Override
    public List<Project> getAllProjects() {
        log.debug("查询所有项目");
        
        // TODO: 从数据库查询所有项目
        // QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        // queryWrapper.orderByDesc("created_at");
        // return projectRepository.selectList(queryWrapper);
        
        // 临时返回空列表，实际应该从数据库查询
        return new ArrayList<>();
    }
    
    @Override
    public List<Project> getActiveProjects() {
        log.debug("查询活跃项目");
        
        // TODO: 从数据库查询活跃项目
        // QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("status", Project.ProjectStatus.IN_PROGRESS.getCode());
        // queryWrapper.orderByDesc("created_at");
        // return projectRepository.selectList(queryWrapper);
        
        // 临时返回空列表，实际应该从数据库查询
        return new ArrayList<>();
    }
    
    @Override
    @Transactional
    public void startProject(Long id) {
        log.info("开始项目: ID={}", id);
        
        Project project = getProjectById(id);
        if (project == null) {
            throw new BusinessException(404, "项目不存在");
        }
        
        // 领域服务验证
        projectDomainService.validateProjectCanStart(project);
        
        // 开始项目
        project.start();
        
        // TODO: 更新到数据库
        // projectRepository.updateById(project);
        
        log.info("项目开始成功: ID={}, 名称={}", project.getId(), project.getProjectName());
    }
    
    @Override
    @Transactional
    public void endProject(Long id) {
        log.info("结束项目: ID={}", id);
        
        Project project = getProjectById(id);
        if (project == null) {
            throw new BusinessException(404, "项目不存在");
        }
        
        // 领域服务验证
        projectDomainService.validateProjectCanEnd(project);
        
        // 结束项目
        project.end();
        
        // TODO: 更新到数据库
        // projectRepository.updateById(project);
        
        log.info("项目结束成功: ID={}, 名称={}", project.getId(), project.getProjectName());
    }
    
    @Override
    public boolean isProjectNameAvailable(String projectName, Long excludeId) {
        if (!StringUtils.hasText(projectName)) {
            return false;
        }
        
        // TODO: 检查项目名称是否可用
        // QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("project_name", projectName);
        // if (excludeId != null) {
        //     queryWrapper.ne("id", excludeId);
        // }
        // return projectRepository.selectCount(queryWrapper) == 0;
        
        // 临时返回true，实际应该从数据库检查
        log.debug("检查项目名称可用性: {}, 排除ID={}", projectName, excludeId);
        return true;
    }
    
    @Override
    public List<Project> getProjectsNearExpiry() {
        log.debug("查询即将到期的项目");
        
        // TODO: 查询即将到期的项目
        // List<Project> allProjects = getAllProjects();
        // return allProjects.stream()
        //         .filter(projectDomainService::isProjectNearExpiry)
        //         .collect(Collectors.toList());
        
        // 临时返回空列表，实际应该从数据库查询
        return new ArrayList<>();
    }
    
    /**
     * 解析日期时间字符串
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            throw new BusinessException(400, "日期时间格式不正确: " + dateTimeStr);
        }
    }
}
