package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

/**
 * 商城端微信支付响应
 */
@Data
public class MallWechatPayResponse {
    
    /**
     * 微信支付订单号
     */
    private String prepayId;
    
    /**
     * 支付参数（用于前端调起支付）
     */
    private String payParams;
    
    /**
     * 支付二维码URL（用于扫码支付）
     */
    private String qrCodeUrl;
    
    /**
     * 支付状态: pending, success, failed, cancelled
     */
    private String payStatus;
    
    /**
     * 支付过期时间（时间戳）
     */
    private Long expireTime;
}
