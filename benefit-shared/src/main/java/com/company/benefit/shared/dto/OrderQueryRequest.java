package com.company.benefit.shared.dto;

import lombok.Data;

/**
 * 订单查询请求DTO
 */
@Data
public class OrderQueryRequest {
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 订单状态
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
