package com.company.benefit.service;

import com.company.benefit.model.BenefitProject;

import java.util.List;

public interface BenefitProjectService {
    List<BenefitProject> getAllProjects();
    
    BenefitProject getProjectById(Long id);
    
    BenefitProject createProject(BenefitProject project);
    
    BenefitProject updateProject(BenefitProject project);
    
    void deleteProject(Long id);
    
    List<BenefitProject> getActiveProjects();
    
    // 添加缺失的方法
    BenefitProject getProjectByName(String projectName);
    void startProject(Long projectId);
    void endProject(Long projectId);
}
