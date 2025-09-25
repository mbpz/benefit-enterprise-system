package com.company.benefit.modules.product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product")
public class Product {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String productName;
    
    private String description;
    
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    private String imageUrl;
    
    private Integer stock;
    
    private Long categoryId;
    
    private Integer status;
    
    private Integer sortOrder;
    
    private String tags;
    
    private String specifications;
    
    private Integer weight;
    
    private Integer volume;
    
    private Integer salesCount;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 检查是否有库存
     */
    public boolean hasStock() {
        return stock != null && stock > 0;
    }
    
    /**
     * 检查是否有足够库存
     */
    public boolean hasEnoughStock(int quantity) {
        return stock != null && stock >= quantity;
    }
    
    /**
     * 减少库存
     */
    public void reduceStock(int quantity) {
        if (hasEnoughStock(quantity)) {
            this.stock -= quantity;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalArgumentException("库存不足");
        }
    }
    
    /**
     * 增加库存
     */
    public void increaseStock(int quantity) {
        this.stock += quantity;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查是否上架
     */
    public boolean isOnSale() {
        return status != null && status == 1;
    }
    
    /**
     * 上架商品
     */
    public void putOnSale() {
        this.status = 1;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 下架商品
     */
    public void takeOffSale() {
        this.status = 0;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 计算折扣
     */
    public BigDecimal getDiscount() {
        if (originalPrice == null || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return originalPrice.subtract(price).divide(originalPrice, 2, BigDecimal.ROUND_HALF_UP);
    }
}
