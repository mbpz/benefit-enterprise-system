package com.company.benefit.modules.participant.infrastructure.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.participant.application.dto.ParticipantCreateRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantQueryRequest;
import com.company.benefit.modules.participant.application.dto.ParticipantUpdateRequest;
import com.company.benefit.modules.participant.application.service.ParticipantApplicationService;
import com.company.benefit.modules.participant.domain.entity.Participant;
import com.company.benefit.modules.shared.application.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 参与者管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/participants")
@RequiredArgsConstructor
public class ParticipantController {
    
    private final ParticipantApplicationService participantApplicationService;
    
    /**
     * 创建参与者
     */
    @PostMapping("/create")
    public ApiResponse<Participant> createParticipant(@Valid @RequestBody ParticipantCreateRequest request) {
        log.info("创建参与者请求: 项目ID={}, 员工ID={}", request.getProjectId(), request.getEmployeeId());
        try {
            Participant participant = participantApplicationService.createParticipant(request);
            return ApiResponse.success(participant);
        } catch (Exception e) {
            log.error("创建参与者失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建参与者失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新参与者
     */
    @PostMapping("/update")
    public ApiResponse<Participant> updateParticipant(@Valid @RequestBody ParticipantUpdateRequest request) {
        log.info("更新参与者请求: ID={}", request.getId());
        try {
            Participant participant = participantApplicationService.updateParticipant(request.getId(), request);
            return ApiResponse.success(participant);
        } catch (Exception e) {
            log.error("更新参与者失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新参与者失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除参与者
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteParticipant(@RequestBody ParticipantDeleteRequest request) {
        log.info("删除参与者请求: ID={}", request.getId());
        try {
            participantApplicationService.deleteParticipant(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除参与者失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除参与者失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取参与者详情
     */
    @PostMapping("/detail")
    public ApiResponse<Participant> getParticipantById(@RequestBody ParticipantDetailRequest request) {
        log.info("获取参与者详情请求: ID={}", request.getId());
        try {
            Participant participant = participantApplicationService.getParticipantById(request.getId());
            if (participant == null) {
                return ApiResponse.error("参与者不存在");
            }
            return ApiResponse.success(participant);
        } catch (Exception e) {
            log.error("获取参与者详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取参与者详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取参与者列表（分页）
     */
    @PostMapping("/list")
    public ApiResponse<Page<Participant>> getParticipantList(@Valid @RequestBody ParticipantQueryRequest request) {
        log.info("获取参与者列表请求: {}", request);
        try {
            Page<Participant> page = participantApplicationService.getParticipantList(request);
            return ApiResponse.success(page);
        } catch (Exception e) {
            log.error("获取参与者列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取参与者列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据项目ID获取参与者列表
     */
    @PostMapping("/by-project")
    public ApiResponse<List<Participant>> getParticipantsByProjectId(@RequestBody ParticipantByProjectRequest request) {
        log.info("根据项目ID获取参与者列表请求: 项目ID={}", request.getProjectId());
        try {
            List<Participant> participants = participantApplicationService.getParticipantsByProjectId(request.getProjectId());
            return ApiResponse.success(participants);
        } catch (Exception e) {
            log.error("根据项目ID获取参与者列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("根据项目ID获取参与者列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 参与者参与项目
     */
    @PostMapping("/join")
    public ApiResponse<Void> joinProject(@RequestBody ParticipantJoinRequest request) {
        log.info("参与者参与项目请求: ID={}", request.getId());
        try {
            participantApplicationService.joinProject(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("参与者参与项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("参与者参与项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 参与者取消参与项目
     */
    @PostMapping("/cancel")
    public ApiResponse<Void> cancelParticipation(@RequestBody ParticipantCancelRequest request) {
        log.info("参与者取消参与项目请求: ID={}", request.getId());
        try {
            participantApplicationService.cancelParticipation(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("参与者取消参与项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("参与者取消参与项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量创建参与者
     */
    @PostMapping("/batch-create")
    public ApiResponse<List<Participant>> batchCreateParticipants(@Valid @RequestBody List<ParticipantCreateRequest> request) {
        log.info("批量创建参与者请求: 数量={}", request.size());
        try {
            List<Participant> participants = participantApplicationService.batchCreateParticipants(request);
            return ApiResponse.success(participants);
        } catch (Exception e) {
            log.error("批量创建参与者失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量创建参与者失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量导入参与者
     */
    @PostMapping("/batch-import")
    public ApiResponse<List<Participant>> batchImportParticipants(@Valid @RequestBody ParticipantBatchImportRequest request) {
        log.info("批量导入参与者请求: 项目ID={}, 数量={}", request.getProjectId(), request.getParticipants().size());
        try {
            List<Participant> participants = participantApplicationService.batchImportParticipants(
                    request.getProjectId(), request.getParticipants());
            return ApiResponse.success(participants);
        } catch (Exception e) {
            log.error("批量导入参与者失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量导入参与者失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取项目参与者数量
     */
    @PostMapping("/count")
    public ApiResponse<Long> getParticipantCountByProjectId(@RequestBody ParticipantCountRequest request) {
        log.info("获取项目参与者数量请求: 项目ID={}", request.getProjectId());
        try {
            long count = participantApplicationService.getParticipantCountByProjectId(request.getProjectId());
            return ApiResponse.success(count);
        } catch (Exception e) {
            log.error("获取项目参与者数量失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取项目参与者数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查参与者是否已参与项目
     */
    @PostMapping("/check-joined")
    public ApiResponse<Boolean> checkParticipantJoined(@RequestBody ParticipantCheckJoinedRequest request) {
        log.info("检查参与者是否已参与项目请求: 项目ID={}, 员工ID={}", request.getProjectId(), request.getEmployeeId());
        try {
            boolean joined = participantApplicationService.isParticipantAlreadyJoined(
                    request.getProjectId(), request.getEmployeeId());
            return ApiResponse.success(joined);
        } catch (Exception e) {
            log.error("检查参与者是否已参与项目失败: {}", e.getMessage(), e);
            return ApiResponse.error("检查参与者是否已参与项目失败: " + e.getMessage());
        }
    }
    
    // 请求对象类
    public static class ParticipantDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ParticipantDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ParticipantByProjectRequest {
        private Long projectId;
        
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
    }
    
    public static class ParticipantJoinRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ParticipantCancelRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ParticipantBatchImportRequest {
        private Long projectId;
        private List<ParticipantCreateRequest> participants;
        
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
        
        public List<ParticipantCreateRequest> getParticipants() { return participants; }
        public void setParticipants(List<ParticipantCreateRequest> participants) { this.participants = participants; }
    }
    
    public static class ParticipantCountRequest {
        private Long projectId;
        
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
    }
    
    public static class ParticipantCheckJoinedRequest {
        private Long projectId;
        private String employeeId;
        
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
        
        public String getEmployeeId() { return employeeId; }
        public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    }
}
