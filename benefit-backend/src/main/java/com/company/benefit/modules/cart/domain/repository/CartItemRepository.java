package com.company.benefit.modules.cart.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.modules.cart.domain.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车项仓储接口
 */
@Mapper
public interface CartItemRepository extends BaseMapper<CartItem> {
    
    /**
     * 根据用户ID获取购物车项
     */
    List<CartItem> findByUserId(@Param("userId") String userId);
    
    /**
     * 根据用户ID和商品ID获取购物车项
     */
    CartItem findByUserIdAndProductId(@Param("userId") String userId, @Param("productId") Long productId);
    
    /**
     * 根据用户ID删除购物车项
     */
    void deleteByUserId(@Param("userId") String userId);
    
    /**
     * 根据用户ID和商品ID删除购物车项
     */
    void deleteByUserIdAndProductId(@Param("userId") String userId, @Param("productId") Long productId);
}
