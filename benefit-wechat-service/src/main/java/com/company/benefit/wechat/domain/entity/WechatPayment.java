package com.company.benefit.wechat.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 微信支付实体
 */
@Data
@TableName("wechat_payments")
public class WechatPayment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 微信支付订单号
     */
    private String prepayId;
    
    /**
     * 微信交易号
     */
    private String transactionId;
    
    /**
     * 支付金额（分）
     */
    private Integer amount;
    
    /**
     * 支付状态: pending, success, failed, cancelled
     */
    private String status;
    
    /**
     * 支付方式: JSAPI, NATIVE, APP, H5
     */
    private String tradeType;
    
    /**
     * 用户OpenID
     */
    private String openId;
    
    /**
     * 支付时间
     */
    private LocalDateTime paidAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
