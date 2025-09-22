package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.BenefitProject;
import com.company.benefit.model.Participant;
import com.company.benefit.repository.BenefitProjectRepository;
import com.company.benefit.repository.ParticipantRepository;
import com.company.benefit.service.ParticipantService;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 参与员工服务实现（完善版 - 批量导入优化）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;
    private final BenefitProjectRepository projectRepository;
    private final RedisUtil redisUtil;

    /**
     * 批量导入参与员工（异步处理）
     */
    @Override
    @Async // 异步执行，适合大数据量导入
    @Transactional
    public void addParticipantsToProject(Long projectId, List<String> phones) {
        importParticipants(projectId, phones);
    }

    @Async // 异步执行，适合大数据量导入
    @Transactional
    public void importParticipants(Long projectId, List<String> phones) {
        log.info("开始批量导入参与员工，项目ID: {}, 手机号数量: {}", projectId, phones.size());
        
        // 1. 验证项目状态
        BenefitProject project = projectRepository.selectById(projectId);
        if (project == null) {
            log.error("项目不存在，项目ID: {}", projectId);
            throw new BusinessException("项目不存在");
        }
        
        if (project.getStatus() != 0) { // 0-下线状态才能修改参与人员
            log.error("项目状态不允许导入，项目ID: {}, 当前状态: {}", projectId, project.getStatus());
            throw new BusinessException("只有未上线项目才能导入参与人员");
        }
        
        // 2. 数据清洗与校验
        List<String> validPhones = validatePhones(phones);
        if (validPhones.isEmpty()) {
            log.warn("没有有效手机号需要导入，项目ID: {}", projectId);
            return;
        }
        
        // 3. 去重（排除已存在的手机号）
        List<String> existingPhones = participantRepository.findPhonesByProjectId(projectId);
        Set<String> existingPhoneSet = existingPhones.stream().collect(Collectors.toSet());
        List<String> newPhones = validPhones.stream()
            .filter(phone -> !existingPhoneSet.contains(phone))
            .collect(Collectors.toList());
        
        if (newPhones.isEmpty()) {
            log.warn("所有手机号已存在，无需重复导入，项目ID: {}", projectId);
            return;
        }
        
        log.info("项目ID: {}，有效新手机号数量: {}", projectId, newPhones.size());
        
        // 4. 批量插入（分批次，每批500条）
        int batchSize = 500;
        for (int i = 0; i < newPhones.size(); i += batchSize) {
            int end = Math.min(i + batchSize, newPhones.size());
            List<String> batchPhones = newPhones.subList(i, end);
            
            List<Participant> participants = batchPhones.stream()
                .map(phone -> {
                    Participant participant = new Participant();
                    participant.setProjectId(projectId);
                    participant.setPhone(phone);
                    participant.setStatus(1); // 默认有效状态
                    return participant;
                })
                .collect(Collectors.toList());
            
            participantRepository.batchInsert(participants);
            log.info("项目ID: {}，批量导入批次完成，批次: {}/{}", projectId, (i / batchSize) + 1, (newPhones.size() + batchSize - 1) / batchSize);
        }
        
        // 5. 更新缓存
        String cacheKey = "benefit:project:" + projectId + ":participants:set";
        redisUtil.sSet(cacheKey, newPhones.toArray());
        redisUtil.expire(cacheKey, 7200); // 缓存2小时
        
        log.info("批量导入参与员工完成，项目ID: {}, 成功导入: {}", projectId, newPhones.size());
    }

    /**
     * 手机号格式校验
     */
    private List<String> validatePhones(List<String> phones) {
        List<String> validPhones = new ArrayList<>();
        
        for (String phone : phones) {
            // 1. 去除空格
            String trimmedPhone = phone.trim();
            
            // 2. 校验格式（11位数字）
            if (trimmedPhone.matches("^1[3-9]\\d{9}$")) {
                validPhones.add(trimmedPhone);
            } else {
                log.warn("无效手机号格式: {}", phone);
            }
        }
        
        return validPhones;
    }

    @Override
    public List<Participant> getParticipantsByProject(Long projectId) {
        QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_id", projectId);
        return participantRepository.selectList(queryWrapper);
    }

    @Override
    public Participant addParticipant(Participant participant) {
        participantRepository.insert(participant);
        return participant;
    }

    @Override
    public void removeParticipant(Long participantId) {
        participantRepository.deleteById(participantId);
    }

    @Override
    public Participant updateParticipant(Participant participant) {
        participantRepository.updateById(participant);
        return participant;
    }

    @Override
    public List<Participant> getParticipantsByEmployee(String employeeId) {
        QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("employee_id", employeeId);
        return participantRepository.selectList(queryWrapper);
    }

    @Override
    public boolean validateParticipant(Long projectId, String phone) {
        QueryWrapper<Participant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_id", projectId)
                   .eq("phone", phone)
                   .eq("status", 1);
        return participantRepository.selectCount(queryWrapper) > 0;
    }
}