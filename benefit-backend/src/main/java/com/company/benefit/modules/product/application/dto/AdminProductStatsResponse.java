package com.company.benefit.modules.product.application.dto;

import lombok.Data;

/**
 * 管理端商品统计响应
 */
@Data
public class AdminProductStatsResponse {
    
    /**
     * 商品总数
     */
    private Long totalProducts;
    
    /**
     * 上架商品数
     */
    private Long onSaleProducts;
    
    /**
     * 下架商品数
     */
    private Long offSaleProducts;
    
    /**
     * 库存不足商品数
     */
    private Long lowStockProducts;
    
    /**
     * 总库存数量
     */
    private Long totalStock;
    
    /**
     * 总商品价值
     */
    private Double totalValue;
    
    /**
     * 平均价格
     */
    private Double averagePrice;
    
    /**
     * 最高价格
     */
    private Double maxPrice;
    
    /**
     * 最低价格
     */
    private Double minPrice;
    
    /**
     * 总销量
     */
    private Long totalSales;
    
    /**
     * 平均销量
     */
    private Double averageSales;
}
