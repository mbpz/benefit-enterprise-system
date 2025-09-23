package com.company.benefit.modules.user.domain.repository;

import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员用户仓储接口
 * 领域层定义的仓储接口
 */
@Mapper
public interface AdminUserRepository extends BaseMapper<AdminUser> {
    
    /**
     * 根据用户名查找用户
     */
    AdminUser findByUsername(String username);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
}
