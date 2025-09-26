package com.company.benefit.shared.dto;

import lombok.Data;

/**
 * 产品查询请求DTO
 */
@Data
public class ProductQueryRequest {
    
    /**
     * 产品名称
     */
    private String productName;
    
    /**
     * 产品分类ID
     */
    private Long categoryId;
    
    /**
     * 产品状态
     */
    private Integer status;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 页大小
     */
    private Integer pageSize = 10;
}
