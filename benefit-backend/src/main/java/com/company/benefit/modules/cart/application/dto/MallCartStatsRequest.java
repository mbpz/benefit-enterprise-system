package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端购物车统计请求
 */
@Data
public class MallCartStatsRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
