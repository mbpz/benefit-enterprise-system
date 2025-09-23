package com.company.benefit.modules.participant.domain.service;

import com.company.benefit.modules.participant.domain.entity.Participant;

import java.util.List;

/**
 * 参与者领域服务接口
 */
public interface ParticipantDomainService {
    
    /**
     * 验证参与者创建
     * @param participant 参与者实体
     */
    void validateParticipantCreation(Participant participant);
    
    /**
     * 验证参与者更新
     * @param participant 参与者实体
     */
    void validateParticipantUpdate(Participant participant);
    
    /**
     * 验证参与者唯一性（同一项目下员工ID唯一）
     * @param projectId 项目ID
     * @param employeeId 员工ID
     * @param participantId 参与者ID（更新时传入，创建时为null）
     */
    void validateParticipantUnique(Long projectId, String employeeId, Long participantId);
    
    /**
     * 验证参与者信息完整性
     * @param participant 参与者实体
     */
    void validateParticipantInfo(Participant participant);
    
    /**
     * 验证批量参与者数据
     * @param participants 参与者列表
     */
    void validateBatchParticipants(List<Participant> participants);
    
    /**
     * 检查参与者是否可以参与项目
     * @param participant 参与者实体
     */
    void validateParticipantCanJoin(Participant participant);
    
    /**
     * 检查参与者是否可以取消参与
     * @param participant 参与者实体
     */
    void validateParticipantCanCancel(Participant participant);
    
    /**
     * 验证参与者电话号码格式
     * @param phone 电话号码
     * @return 是否有效
     */
    boolean validatePhoneFormat(String phone);
    
    /**
     * 检查参与者是否已参与项目
     * @param projectId 项目ID
     * @param employeeId 员工ID
     * @return 是否已参与
     */
    boolean isParticipantAlreadyJoined(Long projectId, String employeeId);
}
