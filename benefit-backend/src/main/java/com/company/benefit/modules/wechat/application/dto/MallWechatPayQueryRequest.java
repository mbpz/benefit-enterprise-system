package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端微信支付查询请求
 */
@Data
public class MallWechatPayQueryRequest {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
}
