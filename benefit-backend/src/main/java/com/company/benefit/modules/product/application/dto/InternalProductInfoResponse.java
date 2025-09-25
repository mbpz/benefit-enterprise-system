package com.company.benefit.modules.product.application.dto;

import lombok.Data;

/**
 * 内部服务商品信息响应
 */
@Data
public class InternalProductInfoResponse {
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品价格
     */
    private Double price;
    
    /**
     * 商品库存
     */
    private Integer stock;
    
    /**
     * 商品状态: 0-下架, 1-上架
     */
    private Integer status;
    
    /**
     * 商品分类ID
     */
    private Long categoryId;
    
    /**
     * 商品图片
     */
    private String imageUrl;
    
    /**
     * 商品描述
     */
    private String description;
}
