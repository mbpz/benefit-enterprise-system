package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

/**
 * 商城购物车查询请求
 */
@Data
public class MallCartQueryRequest {
    
    private Long userId;
    
    private Long productId;
    
    private String keyword;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 20;
}