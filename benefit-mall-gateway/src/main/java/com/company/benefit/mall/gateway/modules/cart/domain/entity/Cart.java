package com.company.benefit.mall.gateway.modules.cart.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车领域实体
 */
@Data
public class Cart {
    
    private Long id;
    
    private Long userId;
    
    private List<CartItem> items;
    
    private Integer totalItems;
    
    private BigDecimal totalAmount;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 计算总商品数量
     */
    public void calculateTotalItems() {
        if (items != null) {
            totalItems = items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
        } else {
            totalItems = 0;
        }
    }
    
    /**
     * 计算总金额
     */
    public void calculateTotalAmount() {
        if (items != null) {
            totalAmount = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            totalAmount = BigDecimal.ZERO;
        }
    }
    
    /**
     * 添加商品到购物车
     */
    public void addItem(CartItem item) {
        if (items == null) {
            items = new java.util.ArrayList<>();
        }
        
        // 检查是否已存在相同商品
        CartItem existingItem = findItemByProductId(item.getProductId());
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
            existingItem.calculateSubtotal();
        } else {
            items.add(item);
        }
        
        calculateTotalItems();
        calculateTotalAmount();
    }
    
    /**
     * 移除购物车商品
     */
    public void removeItem(Long productId) {
        if (items != null) {
            items.removeIf(item -> item.getProductId().equals(productId));
            calculateTotalItems();
            calculateTotalAmount();
        }
    }
    
    /**
     * 更新商品数量
     */
    public void updateItemQuantity(Long productId, Integer quantity) {
        if (items != null) {
            CartItem item = findItemByProductId(productId);
            if (item != null) {
                if (quantity <= 0) {
                    removeItem(productId);
                } else {
                    item.setQuantity(quantity);
                    item.calculateSubtotal();
                    calculateTotalItems();
                    calculateTotalAmount();
                }
            }
        }
    }
    
    /**
     * 清空购物车
     */
    public void clear() {
        if (items != null) {
            items.clear();
            calculateTotalItems();
            calculateTotalAmount();
        }
    }
    
    /**
     * 判断购物车是否为空
     */
    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
    
    private CartItem findItemByProductId(Long productId) {
        if (items == null) {
            return null;
        }
        return items.stream()
            .filter(item -> item.getProductId().equals(productId))
            .findFirst()
            .orElse(null);
    }
}
