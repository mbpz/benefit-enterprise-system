package com.company.benefit.modules.cart.application.service;

import com.company.benefit.modules.cart.application.dto.CartItemCreateRequest;
import com.company.benefit.modules.cart.application.dto.CartItemDeleteRequest;
import com.company.benefit.modules.cart.application.dto.CartItemQueryRequest;
import com.company.benefit.modules.cart.application.dto.CartItemUpdateRequest;
import com.company.benefit.modules.cart.domain.entity.CartItem;

import java.util.List;

/**
 * 购物车应用服务接口
 */
public interface CartApplicationService {
    
    /**
     * 获取购物车列表
     */
    List<CartItem> getCartItems(CartItemQueryRequest request);
    
    /**
     * 添加到购物车
     */
    CartItem addToCart(CartItemCreateRequest request);
    
    /**
     * 更新购物车项数量
     */
    CartItem updateCartItem(CartItemUpdateRequest request);
    
    /**
     * 从购物车删除
     */
    void removeFromCart(CartItemDeleteRequest request);
    
    /**
     * 清空购物车
     */
    void clearCart(String userId);
}
