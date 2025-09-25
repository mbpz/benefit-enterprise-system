package com.company.benefit.modules.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;

/**
 * 商城端订单退款请求
 */
@Data
public class MallOrderRefundRequest {
    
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
     * 退款原因
     */
    @NotBlank(message = "退款原因不能为空")
    private String reason;
    
    /**
     * 退款金额（可选，不填则全额退款）
     */
    private Double refundAmount;
}
