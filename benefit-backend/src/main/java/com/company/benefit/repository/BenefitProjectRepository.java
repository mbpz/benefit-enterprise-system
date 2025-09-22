package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.BenefitProject;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BenefitProjectRepository extends BaseMapper<BenefitProject> {
    
    /**
     * 统计符合条件的项目数量
     */
    default int count(QueryWrapper<BenefitProject> queryWrapper) {
        return Math.toIntExact(selectCount(queryWrapper));
    }
}
