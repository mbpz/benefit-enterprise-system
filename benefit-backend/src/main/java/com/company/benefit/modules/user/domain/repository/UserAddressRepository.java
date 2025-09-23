package com.company.benefit.modules.user.domain.repository;

import com.company.benefit.modules.user.domain.entity.UserAddress;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户地址仓储接口
 */
@Mapper
public interface UserAddressRepository extends BaseMapper<UserAddress> {
    
    /**
     * 根据用户ID查找地址列表
     */
    List<UserAddress> findByUserId(Long userId);
    
    /**
     * 查找用户的默认地址
     */
    UserAddress findDefaultByUserId(Long userId);
    
    /**
     * 取消用户的所有默认地址
     */
    void clearDefaultByUserId(Long userId);
}
