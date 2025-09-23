package com.company.benefit.mall.gateway.modules.order.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单商品实体
 */
@Data
public class OrderItem {
    
    private Long id;
    
    private Long orderId;
    
    private Long productId;
    
    private String productName;
    
    private String productImage;
    
    private BigDecimal productPrice;
    
    private Integer quantity;
    
    private BigDecimal subtotal;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 计算小计
     */
    public void calculateSubtotal() {
        if (productPrice != null && quantity != null) {
            subtotal = productPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }
    
    /**
     * 设置数量并计算小计
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity != null ? Math.max(quantity, 0) : 0;
        calculateSubtotal();
    }
}
