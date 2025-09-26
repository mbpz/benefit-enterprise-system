package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品查询响应DTO
 */
@Data
public class ProductQueryResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 商品列表
     */
    private List<Object> products;
    
    /**
     * 总数
     */
    private Long total;
    
    /**
     * 页码
     */
    private Integer pageNum;
    
    /**
     * 页大小
     */
    private Integer pageSize;
}