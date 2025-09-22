package com.company.benefit.service;

import com.company.benefit.model.CartItem;

import java.util.List;

public interface CartService {
    List<CartItem> getCartItems(String userId);
    List<CartItem> getCartList(String userId); // 别名方法
    
    CartItem addToCart(CartItem cartItem);
    CartItem addToCart(String userId, Long productId, Integer quantity); // 重载方法
    
    void updateQuantity(String userId, Long productId, Integer quantity);
    
    void removeFromCart(String userId, Long productId);
    
    void clearCart(String userId);
}
