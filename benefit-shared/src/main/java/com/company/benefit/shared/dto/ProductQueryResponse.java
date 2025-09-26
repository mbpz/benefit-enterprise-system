package com.company.benefit.shared.dto;

import lombok.Data;
import java.util.List;

/**
 * 产品查询响应DTO
 */
@Data
public class ProductQueryResponse {
    
    /**
     * 产品列表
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
