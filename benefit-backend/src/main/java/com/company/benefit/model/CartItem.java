package com.company.benefit.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车商品项
 */
@Data
public class CartItem {
    private String userId;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal productPrice;
    private Integer quantity;
}