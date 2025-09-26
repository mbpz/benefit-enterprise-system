package com.company.benefit.shared.dto;

import lombok.Data;
import java.util.List;

/**
 * 订单查询响应DTO
 */
@Data
public class OrderQueryResponse {
    
    /**
     * 订单列表
     */
    private List<Object> orders;
    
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
