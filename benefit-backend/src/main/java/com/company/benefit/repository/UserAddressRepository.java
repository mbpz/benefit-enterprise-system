package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserAddressRepository extends BaseMapper<UserAddress> {
    
    /**
     * 根据用户ID查询地址列表
     */
    List<UserAddress> findByUserId(@Param("userId") String userId);
    
    /**
     * 根据用户ID和地址ID查询地址
     */
    UserAddress findByUserIdAndId(@Param("userId") String userId, @Param("id") Long id);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(@Param("userId") String userId, @Param("id") Long id);
    
    /**
     * 取消其他默认地址
     */
    void unsetOtherDefaultAddresses(@Param("userId") String userId, @Param("excludeId") Long excludeId);
}
