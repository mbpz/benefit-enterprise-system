package com.company.benefit.modules.participant.application.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.participant.application.dto.ParticipantCreateRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantQueryRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantUpdateRequest;
import com.company.benefit.modules.participant.domain.entity.Participant;

import java.util.List;

/**
 * 参与者应用服务接口
 */
public interface ParticipantApplicationService {
    
    /**
     * 创建参与者
     * @param request 创建请求
     * @return 参与者实体
     */
    Participant createParticipant(ParticipantCreateRequest request);
    
    /**
     * 更新参与者
     * @param id 参与者ID
     * @param request 更新请求
     * @return 参与者实体
     */
    Participant updateParticipant(Long id, ParticipantUpdateRequest request);
    
    /**
     * 删除参与者
     * @param id 参与者ID
     */
    void deleteParticipant(Long id);
    
    /**
     * 根据ID获取参与者
     * @param id 参与者ID
     * @return 参与者实体
     */
    Participant getParticipantById(Long id);
    
    /**
     * 获取参与者列表（分页）
     * @param request 查询请求
     * @return 分页结果
     */
    Page<Participant> getParticipantList(ParticipantQueryRequest request);
    
    /**
     * 根据项目ID获取参与者列表
     * @param projectId 项目ID
     * @return 参与者列表
     */
    List<Participant> getParticipantsByProjectId(Long projectId);
    
    /**
     * 参与者参与项目
     * @param id 参与者ID
     */
    void joinProject(Long id);
    
    /**
     * 参与者取消参与项目
     * @param id 参与者ID
     */
    void cancelParticipation(Long id);
    
    /**
     * 批量创建参与者
     * @param participants 参与者列表
     * @return 创建结果
     */
    List<Participant> batchCreateParticipants(List<ParticipantCreateRequest> participants);
    
    /**
     * 批量导入参与者
     * @param projectId 项目ID
     * @param participants 参与者列表
     * @return 导入结果
     */
    List<Participant> batchImportParticipants(Long projectId, List<ParticipantCreateRequest> participants);
    
    /**
     * 根据项目ID获取参与者数量
     * @param projectId 项目ID
     * @return 参与者数量
     */
    long getParticipantCountByProjectId(Long projectId);
    
    /**
     * 检查参与者是否已参与项目
     * @param projectId 项目ID
     * @param employeeId 员工ID
     * @return 是否已参与
     */
    boolean isParticipantAlreadyJoined(Long projectId, String employeeId);
}
