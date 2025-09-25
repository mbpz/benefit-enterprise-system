package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

/**
 * 商城端微信支付状态响应
 */
@Data
public class MallWechatPayStatusResponse {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 微信支付订单号
     */
    private String prepayId;
    
    /**
     * 支付状态: pending, success, failed, cancelled
     */
    private String payStatus;
    
    /**
     * 支付时间
     */
    private String payTime;
    
    /**
     * 支付金额（分）
     */
    private Integer amount;
    
    /**
     * 支付方式
     */
    private String payMethod;
}
