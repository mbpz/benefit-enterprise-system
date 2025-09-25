package com.company.benefit.modules.product.application.dto;

import com.company.benefit.modules.product.domain.entity.Product;
import lombok.Data;

import java.util.List;

/**
 * 管理端商品列表响应
 */
@Data
public class AdminProductListResponse {
    
    /**
     * 商品列表
     */
    private List<Product> products;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码
     */
    private Integer pageNum;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer totalPages;
    
    /**
     * 是否有下一页
     */
    private Boolean hasNext;
    
    /**
     * 是否有上一页
     */
    private Boolean hasPrev;
}
