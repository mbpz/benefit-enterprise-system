package com.company.benefit.modules.product.application.dto;

import lombok.Data;

/**
 * 管理端商品统计请求
 */
@Data
public class AdminProductStatsRequest {
    
    /**
     * 统计时间范围 - 开始时间
     */
    private String startTime;
    
    /**
     * 统计时间范围 - 结束时间
     */
    private String endTime;
    
    /**
     * 分类ID（可选）
     */
    private Long categoryId;
    
    /**
     * 商品状态（可选）
     */
    private Integer status;
}
