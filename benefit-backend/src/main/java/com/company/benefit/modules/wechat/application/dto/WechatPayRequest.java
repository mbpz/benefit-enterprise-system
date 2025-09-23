package com.company.benefit.modules.wechat.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 微信支付请求
 */
@Data
public class WechatPayRequest {
    
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    
    @NotNull(message = "支付金额不能为空")
    @Positive(message = "支付金额必须大于0")
    private BigDecimal amount;
    
    @NotBlank(message = "商品描述不能为空")
    private String description;
    
    @NotBlank(message = "用户openid不能为空")
    private String openid;
}
