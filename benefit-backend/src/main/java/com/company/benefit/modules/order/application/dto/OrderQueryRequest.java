package com.company.benefit.modules.order.application.dto;

import lombok.Data;

/**
 * 订单查询请求
 */
@Data
public class OrderQueryRequest {
    
    private Long userId;
    
    private String status;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 20;
    
    private String keyword;
    
    private String startTime;
    
    private String endTime;
}
