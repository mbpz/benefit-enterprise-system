package com.company.benefit.modules.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端订单取消请求
 */
@Data
public class MallOrderCancelRequest {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    /**
     * 用户ID（用于权限验证）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 取消原因
     */
    private String reason;
}
