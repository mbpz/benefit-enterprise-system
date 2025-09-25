package com.company.benefit.user.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.user.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户仓储接口
 */
@Mapper
public interface UserRepository extends BaseMapper<User> {
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
}
