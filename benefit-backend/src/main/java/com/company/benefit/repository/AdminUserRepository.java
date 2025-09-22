package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 管理员数据访问接口
 */
@Mapper
public interface AdminUserRepository extends BaseMapper<AdminUser> {
    
    /**
     * 根据用户名查询管理员
     */
    AdminUser findByUsername(@Param("username") String username);
}
