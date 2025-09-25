package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

/**
 * 商城端购物车统计响应
 */
@Data
public class MallCartStatsResponse {
    
    /**
     * 购物车商品总数
     */
    private Integer totalItems;
    
    /**
     * 购物车商品种类数
     */
    private Integer totalProducts;
    
    /**
     * 购物车总价
     */
    private Double totalPrice;
    
    /**
     * 购物车总数量
     */
    private Integer totalQuantity;
}
