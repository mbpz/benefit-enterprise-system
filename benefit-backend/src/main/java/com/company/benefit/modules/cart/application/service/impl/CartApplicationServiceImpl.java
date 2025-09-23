package com.company.benefit.modules.cart.application.service.impl;

import com.company.benefit.modules.cart.application.dto.CartItemCreateRequest;
import com.company.benefit.modules.cart.application.dto.CartItemDeleteRequest;
import com.company.benefit.modules.cart.application.dto.CartItemQueryRequest;
import com.company.benefit.modules.cart.application.dto.CartItemUpdateRequest;
import com.company.benefit.modules.cart.application.service.CartApplicationService;
import com.company.benefit.modules.cart.domain.entity.CartItem;
import com.company.benefit.modules.cart.domain.repository.CartItemRepository;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.domain.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartApplicationServiceImpl implements CartApplicationService {
    
    private final CartItemRepository cartItemRepository;
    private final ProductApplicationService productApplicationService;
    
    @Override
    public List<CartItem> getCartItems(CartItemQueryRequest request) {
        log.info("获取购物车列表: userId={}", request.getUserId());
        
        List<CartItem> cartItems = cartItemRepository.findByUserId(request.getUserId());
        
        // 更新商品信息（价格、名称等）
        for (CartItem cartItem : cartItems) {
            try {
                Product product = productApplicationService.getProductById(cartItem.getProductId());
                if (product != null) {
                    cartItem.setProductName(product.getProductName());
                    cartItem.setProductImage(product.getImageUrl());
                    cartItem.setProductPrice(product.getPrice());
                }
            } catch (Exception e) {
                log.warn("更新购物车项商品信息失败: productId={}, error={}", cartItem.getProductId(), e.getMessage());
            }
        }
        
        return cartItems;
    }
    
    @Override
    @Transactional
    public CartItem addToCart(CartItemCreateRequest request) {
        log.info("添加到购物车: userId={}, productId={}, quantity={}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        // 验证商品是否存在
        Product product = productApplicationService.getProductById(request.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查商品是否上架
        if (!product.isOnSale()) {
            throw new RuntimeException("商品已下架");
        }
        
        // 检查库存
        if (!product.hasEnoughStock(request.getQuantity())) {
            throw new RuntimeException("库存不足");
        }
        
        // 检查购物车中是否已存在该商品
        CartItem existingItem = cartItemRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());
        
        if (existingItem != null) {
            // 更新数量
            existingItem.updateQuantity(existingItem.getQuantity() + request.getQuantity());
            cartItemRepository.updateById(existingItem);
            return existingItem;
        } else {
            // 创建新的购物车项
            CartItem cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setProductName(product.getProductName());
            cartItem.setProductImage(product.getImageUrl());
            cartItem.setProductPrice(product.getPrice());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setCreatedAt(LocalDateTime.now());
            cartItem.setUpdatedAt(LocalDateTime.now());
            
            cartItemRepository.insert(cartItem);
            return cartItem;
        }
    }
    
    @Override
    @Transactional
    public CartItem updateCartItem(CartItemUpdateRequest request) {
        log.info("更新购物车项: userId={}, productId={}, quantity={}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());
        
        if (cartItem == null) {
            throw new RuntimeException("购物车项不存在");
        }
        
        // 验证商品库存
        Product product = productApplicationService.getProductById(request.getProductId());
        if (product != null && !product.hasEnoughStock(request.getQuantity())) {
            throw new RuntimeException("库存不足");
        }
        
        cartItem.updateQuantity(request.getQuantity());
        cartItemRepository.updateById(cartItem);
        
        return cartItem;
    }
    
    @Override
    @Transactional
    public void removeFromCart(CartItemDeleteRequest request) {
        log.info("从购物车删除: userId={}, productId={}", 
                request.getUserId(), request.getProductId());
        
        cartItemRepository.deleteByUserIdAndProductId(request.getUserId(), request.getProductId());
    }
    
    @Override
    @Transactional
    public void clearCart(String userId) {
        log.info("清空购物车: userId={}", userId);
        
        cartItemRepository.deleteByUserId(userId);
    }
}
