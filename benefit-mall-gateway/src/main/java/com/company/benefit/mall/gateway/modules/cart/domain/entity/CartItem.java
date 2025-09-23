package com.company.benefit.mall.gateway.modules.cart.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车商品实体
 */
@Data
public class CartItem {
    
    private Long id;
    
    private Long cartId;
    
    private Long productId;
    
    private String productName;
    
    private String productImage;
    
    private BigDecimal price;
    
    private Integer quantity;
    
    private BigDecimal subtotal;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 计算小计
     */
    public void calculateSubtotal() {
        if (price != null && quantity != null) {
            subtotal = price.multiply(BigDecimal.valueOf(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }
    
    /**
     * 增加数量
     */
    public void increaseQuantity(Integer addQuantity) {
        if (addQuantity != null && addQuantity > 0) {
            quantity = (quantity != null ? quantity : 0) + addQuantity;
            calculateSubtotal();
        }
    }
    
    /**
     * 减少数量
     */
    public void decreaseQuantity(Integer reduceQuantity) {
        if (reduceQuantity != null && reduceQuantity > 0) {
            quantity = Math.max((quantity != null ? quantity : 0) - reduceQuantity, 0);
            calculateSubtotal();
        }
    }
    
    /**
     * 设置数量
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity != null ? Math.max(quantity, 0) : 0;
        calculateSubtotal();
    }
}
