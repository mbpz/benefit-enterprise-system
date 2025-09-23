package com.company.benefit.modules.participant.domain.service.impl;

import com.company.benefit.modules.participant.domain.entity.Participant;
import com.company.benefit.modules.participant.domain.service.ParticipantDomainService;
import com.company.benefit.modules.shared.domain.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 参与者领域服务实现
 */
@Slf4j
@Service
public class ParticipantDomainServiceImpl implements ParticipantDomainService {
    
    @Override
    public void validateParticipantCreation(Participant participant) {
        log.debug("验证参与者创建: 项目ID={}, 员工ID={}", 
                participant.getProjectId(), participant.getEmployeeId());
        
        // 基本验证
        participant.validate();
        
        // 验证参与者唯一性
        validateParticipantUnique(participant.getProjectId(), 
                participant.getEmployeeId(), null);
        
        // 验证参与者信息完整性
        validateParticipantInfo(participant);
        
        log.debug("参与者创建验证通过: 项目ID={}, 员工ID={}", 
                participant.getProjectId(), participant.getEmployeeId());
    }
    
    @Override
    public void validateParticipantUpdate(Participant participant) {
        log.debug("验证参与者更新: ID={}, 项目ID={}, 员工ID={}", 
                participant.getId(), participant.getProjectId(), participant.getEmployeeId());
        
        // 基本验证
        participant.validate();
        
        // 验证参与者唯一性
        validateParticipantUnique(participant.getProjectId(), 
                participant.getEmployeeId(), participant.getId());
        
        // 验证参与者信息完整性
        validateParticipantInfo(participant);
        
        log.debug("参与者更新验证通过: ID={}", participant.getId());
    }
    
    @Override
    public void validateParticipantUnique(Long projectId, String employeeId, Long participantId) {
        if (projectId == null || projectId <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new BusinessException(400, "员工ID不能为空");
        }
        
        // 这里应该调用仓储层检查唯一性
        // 由于仓储层还未实现，暂时跳过实际检查
        log.debug("验证参与者唯一性: 项目ID={}, 员工ID={}, 参与者ID={}", 
                projectId, employeeId, participantId);
    }
    
    @Override
    public void validateParticipantInfo(Participant participant) {
        // 验证必填字段
        if (participant.getProjectId() == null || participant.getProjectId() <= 0) {
            throw new BusinessException(400, "项目ID不能为空且必须大于0");
        }
        
        if (participant.getEmployeeId() == null || participant.getEmployeeId().trim().isEmpty()) {
            throw new BusinessException(400, "员工ID不能为空");
        }
        
        if (participant.getEmployeeName() == null || participant.getEmployeeName().trim().isEmpty()) {
            throw new BusinessException(400, "员工姓名不能为空");
        }
        
        // 验证字段长度
        if (participant.getEmployeeName().length() > 50) {
            throw new BusinessException(400, "员工姓名长度不能超过50个字符");
        }
        
        if (participant.getDepartment() != null && participant.getDepartment().length() > 100) {
            throw new BusinessException(400, "部门名称长度不能超过100个字符");
        }
        
        // 验证电话号码格式
        if (participant.getPhone() != null && !validatePhoneFormat(participant.getPhone())) {
            throw new BusinessException(400, "电话号码格式不正确");
        }
        
        log.debug("参与者信息验证通过: 员工ID={}, 员工姓名={}", 
                participant.getEmployeeId(), participant.getEmployeeName());
    }
    
    @Override
    public void validateBatchParticipants(List<Participant> participants) {
        if (participants == null || participants.isEmpty()) {
            throw new BusinessException(400, "参与者列表不能为空");
        }
        
        if (participants.size() > 1000) {
            throw new BusinessException(400, "批量导入参与者数量不能超过1000个");
        }
        
        // 检查重复的员工ID
        Map<String, Long> employeeIdCount = participants.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getProjectId() + "_" + p.getEmployeeId(),
                        Collectors.counting()));
        
        List<String> duplicateEmployeeIds = employeeIdCount.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        if (!duplicateEmployeeIds.isEmpty()) {
            throw new BusinessException(400, "批量导入中存在重复的员工ID: " + duplicateEmployeeIds);
        }
        
        // 逐个验证参与者信息
        for (int i = 0; i < participants.size(); i++) {
            try {
                validateParticipantCreation(participants.get(i));
            } catch (Exception e) {
                throw new BusinessException(400, 
                    String.format("第%d个参与者数据验证失败: %s", i + 1, e.getMessage()));
            }
        }
        
        log.debug("批量参与者验证通过: 数量={}", participants.size());
    }
    
    @Override
    public void validateParticipantCanJoin(Participant participant) {
        if (participant == null) {
            throw new BusinessException(400, "参与者不存在");
        }
        
        if (!participant.canParticipate()) {
            throw new BusinessException(400, "该员工已经参与过此项目");
        }
        
        log.debug("参与者参与验证通过: 项目ID={}, 员工ID={}", 
                participant.getProjectId(), participant.getEmployeeId());
    }
    
    @Override
    public void validateParticipantCanCancel(Participant participant) {
        if (participant == null) {
            throw new BusinessException(400, "参与者不存在");
        }
        
        if (!participant.isParticipated()) {
            throw new BusinessException(400, "该员工未参与此项目");
        }
        
        log.debug("参与者取消参与验证通过: 项目ID={}, 员工ID={}", 
                participant.getProjectId(), participant.getEmployeeId());
    }
    
    @Override
    public boolean validatePhoneFormat(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // 电话号码可以为空
        }
        
        return phone.matches("^1[3-9]\\d{9}$");
    }
    
    @Override
    public boolean isParticipantAlreadyJoined(Long projectId, String employeeId) {
        // 这里应该调用仓储层检查
        // 由于仓储层还未实现，暂时返回false
        log.debug("检查参与者是否已参与: 项目ID={}, 员工ID={}", projectId, employeeId);
        return false;
    }
}
