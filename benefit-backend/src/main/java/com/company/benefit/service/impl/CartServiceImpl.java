package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.model.CartItem;
import com.company.benefit.model.Product;
import com.company.benefit.repository.ProductRepository;
import com.company.benefit.service.CartService;
import com.company.benefit.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Autowired
    private ProductRepository productRepository;
    
    private static final String CART_KEY_PREFIX = "cart:";
    
    @Override
    public List<CartItem> getCartItems(String userId) {
        String cartKey = CART_KEY_PREFIX + userId;
        List<CartItem> cartItems = redisUtil.get(cartKey, List.class);
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }
        
        // 填充商品信息
        for (CartItem item : cartItems) {
            if (item.getProductId() != null) {
                Product product = productRepository.selectById(item.getProductId());
                if (product != null) {
                    item.setProductName(product.getName());
                    item.setProductPrice(product.getPrice());
                    item.setProductImage(product.getImageUrl());
                }
            }
        }
        
        return cartItems;
    }
    
    @Override
    public List<CartItem> getCartList(String userId) {
        return getCartItems(userId);
    }
    
    @Override
    public CartItem addToCart(CartItem cartItem) {
        String cartKey = CART_KEY_PREFIX + cartItem.getUserId();
        List<CartItem> cartItems = getCartItems(cartItem.getUserId());
        
        // 检查商品是否已在购物车中
        boolean found = false;
        for (CartItem item : cartItems) {
            if (item.getProductId().equals(cartItem.getProductId())) {
                item.setQuantity(item.getQuantity() + cartItem.getQuantity());
                found = true;
                break;
            }
        }
        
        // 如果商品不在购物车中，添加新项
        if (!found) {
            cartItems.add(cartItem);
        }
        
        // 保存到Redis
        redisUtil.set(cartKey, cartItems, 3600); // 1小时过期
        return cartItem;
    }
    
    @Override
    public CartItem addToCart(String userId, Long productId, Integer quantity) {
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(quantity);
        return addToCart(cartItem);
    }
    
    @Override
    public void updateQuantity(String userId, Long productId, Integer quantity) {
        String cartKey = CART_KEY_PREFIX + userId;
        List<CartItem> cartItems = getCartItems(userId);
        
        for (CartItem item : cartItems) {
            if (item.getProductId().equals(productId)) {
                if (quantity <= 0) {
                    cartItems.remove(item);
                } else {
                    item.setQuantity(quantity);
                }
                break;
            }
        }
        
        redisUtil.set(cartKey, cartItems, 3600);
    }
    
    @Override
    public void removeFromCart(String userId, Long productId) {
        String cartKey = CART_KEY_PREFIX + userId;
        List<CartItem> cartItems = getCartItems(userId);
        
        cartItems.removeIf(item -> item.getProductId().equals(productId));
        
        redisUtil.set(cartKey, cartItems, 3600);
    }
    
    @Override
    public void clearCart(String userId) {
        String cartKey = CART_KEY_PREFIX + userId;
        redisUtil.delete(cartKey);
    }
}