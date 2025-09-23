package com.company.benefit.modules.participant.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.participant.application.dto.ParticipantCreateRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantQueryRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantUpdateRequest;
import com.company.benefit.modules.participant.application.service.ParticipantApplicationService;
import com.company.benefit.modules.participant.domain.entity.Participant;
import com.company.benefit.modules.participant.domain.service.ParticipantDomainService;
import com.company.benefit.modules.shared.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 参与者应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantApplicationServiceImpl implements ParticipantApplicationService {
    
    private final ParticipantDomainService participantDomainService;
    // TODO: 注入参与者仓储接口
    // private final ParticipantRepository participantRepository;
    
    @Override
    @Transactional
    public Participant createParticipant(ParticipantCreateRequest request) {
        log.info("创建参与者: 项目ID={}, 员工ID={}", request.getProjectId(), request.getEmployeeId());
        
        // 创建参与者实体
        Participant participant = new Participant();
        participant.setProjectId(request.getProjectId());
        participant.setEmployeeId(request.getEmployeeId());
        participant.setEmployeeName(request.getEmployeeName());
        participant.setDepartment(request.getDepartment());
        participant.setPhone(request.getPhone());
        participant.setStatus(Participant.ParticipantStatus.NOT_PARTICIPATED.getCode());
        participant.setCreateTime(LocalDateTime.now());
        participant.setUpdateTime(LocalDateTime.now());
        
        // 领域服务验证
        participantDomainService.validateParticipantCreation(participant);
        
        // TODO: 保存到数据库
        // participantRepository.insert(participant);
        
        log.info("参与者创建成功: ID={}, 项目ID={}, 员工ID={}", 
                participant.getId(), participant.getProjectId(), participant.getEmployeeId());
        return participant;
    }
    
    @Override
    @Transactional
    public Participant updateParticipant(Long id, ParticipantUpdateRequest request) {
        log.info("更新参与者: ID={}", id);
        
        // 获取现有参与者
        Participant participant = getParticipantById(id);
        if (participant == null) {
            throw new BusinessException(404, "参与者不存在");
        }
        
        // 更新参与者信息
        participant.setEmployeeName(request.getEmployeeName());
        participant.setDepartment(request.getDepartment());
        participant.setPhone(request.getPhone());
        participant.setUpdateTime(LocalDateTime.now());
        
        // 领域服务验证
        participantDomainService.validateParticipantUpdate(participant);
        
        // TODO: 更新到数据库
        // participantRepository.updateById(participant);
        
        log.info("参与者更新成功: ID={}, 员工ID={}", participant.getId(), participant.getEmployeeId());
        return participant;
    }
    
    @Override
    @Transactional
    public void deleteParticipant(Long id) {
        log.info("删除参与者: ID={}", id);
        
        Participant participant = getParticipantById(id);
        if (participant == null) {
            throw new BusinessException(404, "参与者不存在");
        }
        
        // TODO: 删除参与者
        // participantRepository.deleteById(id);
        
        log.info("参与者删除成功: ID={}, 员工ID={}", participant.getId(), participant.getEmployeeId());
    }
    
    @Override
    public Participant getParticipantById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "参与者ID不能为空且必须大于0");
        }
        
        // TODO: 从数据库查询
        // return participantRepository.selectById(id);
        
        // 临时返回null，实际应该从数据库查询
        log.debug("查询参与者: ID={}", id);
        return null;
    }
    
    @Override
    public Page<Participant> getParticipantList(ParticipantQueryRequest request) {
        log.debug("查询参与者列表: {}", request);
        
        // 构建查询条件
        QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        
        if (request.getProjectId() != null) {
            queryWrapper.eq("project_id", request.getProjectId());
        }
        
        if (StringUtils.hasText(request.getEmployeeIdKeyword())) {
            queryWrapper.like("employee_id", request.getEmployeeIdKeyword());
        }
        
        if (StringUtils.hasText(request.getEmployeeNameKeyword())) {
            queryWrapper.like("employee_name", request.getEmployeeNameKeyword());
        }
        
        if (StringUtils.hasText(request.getDepartmentKeyword())) {
            queryWrapper.like("department", request.getDepartmentKeyword());
        }
        
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        queryWrapper.orderByDesc("create_time");
        
        // 创建分页对象
        Page<Participant> page = new Page<>(request.getPageNum(), request.getPageSize());
        
        // TODO: 执行分页查询
        // return participantRepository.selectPage(page, queryWrapper);
        
        // 临时返回空分页，实际应该从数据库查询
        log.debug("参与者列表查询完成: 页码={}, 每页数量={}", request.getPageNum(), request.getPageSize());
        return page;
    }
    
    @Override
    public List<Participant> getParticipantsByProjectId(Long projectId) {
        if (projectId == null || projectId <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        log.debug("根据项目ID查询参与者: 项目ID={}", projectId);
        
        // TODO: 从数据库查询
        // QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("project_id", projectId);
        // queryWrapper.orderByDesc("create_time");
        // return participantRepository.selectList(queryWrapper);
        
        // 临时返回空列表，实际应该从数据库查询
        return new ArrayList<>();
    }
    
    @Override
    @Transactional
    public void joinProject(Long id) {
        log.info("参与者参与项目: ID={}", id);
        
        Participant participant = getParticipantById(id);
        if (participant == null) {
            throw new BusinessException(404, "参与者不存在");
        }
        
        // 领域服务验证
        participantDomainService.validateParticipantCanJoin(participant);
        
        // 参与项目
        participant.participate();
        
        // TODO: 更新到数据库
        // participantRepository.updateById(participant);
        
        log.info("参与者参与项目成功: ID={}, 员工ID={}", participant.getId(), participant.getEmployeeId());
    }
    
    @Override
    @Transactional
    public void cancelParticipation(Long id) {
        log.info("参与者取消参与项目: ID={}", id);
        
        Participant participant = getParticipantById(id);
        if (participant == null) {
            throw new BusinessException(404, "参与者不存在");
        }
        
        // 领域服务验证
        participantDomainService.validateParticipantCanCancel(participant);
        
        // 取消参与
        participant.cancelParticipation();
        
        // TODO: 更新到数据库
        // participantRepository.updateById(participant);
        
        log.info("参与者取消参与项目成功: ID={}, 员工ID={}", participant.getId(), participant.getEmployeeId());
    }
    
    @Override
    @Transactional
    public List<Participant> batchCreateParticipants(List<ParticipantCreateRequest> participants) {
        if (participants == null || participants.isEmpty()) {
            throw new BusinessException(400, "参与者列表不能为空");
        }
        
        log.info("批量创建参与者: 数量={}", participants.size());
        
        List<Participant> createdParticipants = new ArrayList<>();
        
        for (ParticipantCreateRequest request : participants) {
            try {
                Participant participant = createParticipant(request);
                createdParticipants.add(participant);
            } catch (Exception e) {
                log.error("批量创建参与者失败: 员工ID={}, 错误={}", request.getEmployeeId(), e.getMessage());
                throw new BusinessException(400, "批量创建参与者失败: " + e.getMessage());
            }
        }
        
        log.info("批量创建参与者成功: 数量={}", createdParticipants.size());
        return createdParticipants;
    }
    
    @Override
    @Transactional
    public List<Participant> batchImportParticipants(Long projectId, List<ParticipantCreateRequest> participants) {
        if (projectId == null || projectId <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        if (participants == null || participants.isEmpty()) {
            throw new BusinessException(400, "参与者列表不能为空");
        }
        
        log.info("批量导入参与者: 项目ID={}, 数量={}", projectId, participants.size());
        
        // 设置项目ID
        participants.forEach(participant -> participant.setProjectId(projectId));
        
        // 批量创建参与者
        return batchCreateParticipants(participants);
    }
    
    @Override
    public long getParticipantCountByProjectId(Long projectId) {
        if (projectId == null || projectId <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        log.debug("查询项目参与者数量: 项目ID={}", projectId);
        
        // TODO: 从数据库查询数量
        // QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("project_id", projectId);
        // return participantRepository.selectCount(queryWrapper);
        
        // 临时返回0，实际应该从数据库查询
        return 0;
    }
    
    @Override
    public boolean isParticipantAlreadyJoined(Long projectId, String employeeId) {
        if (projectId == null || projectId <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        if (!StringUtils.hasText(employeeId)) {
            throw new BusinessException(400, "员工ID不能为空");
        }
        
        log.debug("检查参与者是否已参与: 项目ID={}, 员工ID={}", projectId, employeeId);
        
        // TODO: 从数据库检查
        // QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        // queryWrapper.eq("project_id", projectId);
        // queryWrapper.eq("employee_id", employeeId);
        // return participantRepository.selectCount(queryWrapper) > 0;
        
        // 临时返回false，实际应该从数据库检查
        return false;
    }
}
