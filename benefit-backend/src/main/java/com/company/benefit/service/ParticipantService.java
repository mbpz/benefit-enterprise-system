package com.company.benefit.service;

import com.company.benefit.model.Participant;

import java.util.List;

public interface ParticipantService {
    List<Participant> getParticipantsByProject(Long projectId);
    
    Participant addParticipant(Participant participant);
    
    void removeParticipant(Long participantId);
    
    Participant updateParticipant(Participant participant);
    
    List<Participant> getParticipantsByEmployee(String employeeId);
    
    // 添加缺失的方法
    void addParticipantsToProject(Long projectId, List<String> phoneNumbers);
    boolean validateParticipant(Long projectId, String phone);
}
