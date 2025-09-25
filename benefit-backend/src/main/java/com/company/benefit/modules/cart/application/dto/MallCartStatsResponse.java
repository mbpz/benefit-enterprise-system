package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商城购物车统计响应
 */
@Data
public class MallCartStatsResponse {
    
    private Integer totalItems;
    
    private BigDecimal totalAmount;
    
    private Integer totalQuantity;
    
    private Integer uniqueProducts;
}