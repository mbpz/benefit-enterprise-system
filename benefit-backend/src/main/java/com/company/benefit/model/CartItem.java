package com.company.benefit.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车商品项
 */
@Data
public class CartItem {
    private Long productId;
    private String productName;
    private String imageUrl;
    private BigDecimal price;
    private Integer quantity;
}