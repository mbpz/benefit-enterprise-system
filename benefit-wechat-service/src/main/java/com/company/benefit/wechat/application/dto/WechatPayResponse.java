package com.company.benefit.wechat.application.dto;

import lombok.Data;

/**
 * 微信支付响应
 */
@Data
public class WechatPayResponse {
    
    /**
     * 微信支付订单号
     */
    private String prepayId;
    
    /**
     * 支付参数（用于前端调起支付）
     */
    private String payParams;
    
    /**
     * 支付二维码（用于扫码支付）
     */
    private String qrCode;
    
    /**
     * 支付状态
     */
    private String status;
}
