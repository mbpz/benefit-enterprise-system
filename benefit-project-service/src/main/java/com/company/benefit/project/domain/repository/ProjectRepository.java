package com.company.benefit.project.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.project.domain.entity.Project;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目仓储接口
 */
@Mapper
public interface ProjectRepository extends BaseMapper<Project> {
}
