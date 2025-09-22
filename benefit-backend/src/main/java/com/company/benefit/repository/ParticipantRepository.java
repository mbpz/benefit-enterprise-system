package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.Participant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ParticipantRepository extends BaseMapper<Participant> {
    
    /**
     * 根据项目ID查找参与者电话号码
     */
    @Select("SELECT phone FROM participants WHERE project_id = #{projectId}")
    List<String> findPhonesByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 批量插入参与者
     */
    int batchInsert(@Param("list") List<Participant> participants);
}
