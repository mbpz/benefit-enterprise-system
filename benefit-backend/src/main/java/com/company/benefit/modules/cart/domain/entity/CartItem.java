package com.company.benefit.modules.cart.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车项实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cart_item")
public class CartItem {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String userId;
    
    private Long productId;
    
    private String productName;
    
    private String productImage;
    
    private BigDecimal productPrice;
    
    private BigDecimal price;
    
    private Integer quantity;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 计算小计
     */
    public BigDecimal getSubtotal() {
        if (productPrice == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return productPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * 检查数量是否有效
     */
    public boolean isValidQuantity() {
        return quantity != null && quantity > 0;
    }
    
    /**
     * 检查价格是否有效
     */
    public boolean isValidPrice() {
        return productPrice != null && productPrice.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * 更新数量
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity != null && newQuantity > 0) {
            this.quantity = newQuantity;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalArgumentException("数量必须大于0");
        }
    }
}
