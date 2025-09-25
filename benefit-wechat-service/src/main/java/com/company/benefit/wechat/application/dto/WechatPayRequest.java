package com.company.benefit.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 微信支付请求
 */
@Data
public class WechatPayRequest {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    /**
     * 支付金额（分）
     */
    @NotNull(message = "支付金额不能为空")
    @Min(value = 1, message = "支付金额必须大于0")
    private Integer amount;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 用户OpenID
     */
    private String openId;
    
    /**
     * 用户IP地址
     */
    private String clientIp;
}
