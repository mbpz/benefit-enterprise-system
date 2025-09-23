package com.company.benefit.mall.gateway.modules.product.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品领域实体
 */
@Data
public class Product {
    
    private Long id;
    
    private String productName;
    
    private String description;
    
    private String imageUrl;
    
    private List<String> imageUrls;
    
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    private Integer stock;
    
    private Integer sales;
    
    private Long categoryId;
    
    private String categoryName;
    
    private Integer status; // 0:下架, 1:上架
    
    private String brand;
    
    private String model;
    
    private String specifications;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 判断商品是否上架
     */
    public boolean isOnSale() {
        return status != null && status == 1;
    }
    
    /**
     * 判断商品是否有库存
     */
    public boolean hasStock() {
        return stock != null && stock > 0;
    }
    
    /**
     * 判断商品是否热销
     */
    public boolean isHot() {
        return sales != null && sales > 100;
    }
    
    /**
     * 获取折扣率
     */
    public BigDecimal getDiscountRate() {
        if (originalPrice == null || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return price.divide(originalPrice, 2, BigDecimal.ROUND_HALF_UP);
    }
    
    /**
     * 减少库存
     */
    public void reduceStock(Integer quantity) {
        if (stock != null && stock >= quantity) {
            stock -= quantity;
            sales = (sales != null ? sales : 0) + quantity;
        } else {
            throw new RuntimeException("库存不足");
        }
    }
    
    /**
     * 增加库存
     */
    public void increaseStock(Integer quantity) {
        stock = (stock != null ? stock : 0) + quantity;
    }
}
