package com.company.benefit.mall.gateway.modules.payment.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付领域实体
 */
@Data
public class Payment {
    
    private Long id;
    
    private String paymentNo;
    
    private Long orderId;
    
    private Long userId;
    
    private BigDecimal amount;
    
    private String paymentMethod; // WECHAT, ALIPAY, BANK_CARD
    
    private Integer status; // 0:待支付, 1:支付成功, 2:支付失败, 3:已退款
    
    private String statusText;
    
    private String thirdPartyNo;
    
    private String callbackUrl;
    
    private String returnUrl;
    
    private String failureReason;
    
    private LocalDateTime paymentTime;
    
    private LocalDateTime expireTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 判断支付是否成功
     */
    public boolean isSuccess() {
        return status != null && status == 1;
    }
    
    /**
     * 判断支付是否失败
     */
    public boolean isFailed() {
        return status != null && status == 2;
    }
    
    /**
     * 判断支付是否已退款
     */
    public boolean isRefunded() {
        return status != null && status == 3;
    }
    
    /**
     * 判断支付是否已过期
     */
    public boolean isExpired() {
        return expireTime != null && LocalDateTime.now().isAfter(expireTime);
    }
    
    /**
     * 支付成功
     */
    public void paySuccess(String thirdPartyNo) {
        if (status != null && status == 0) {
            this.status = 1;
            this.statusText = "支付成功";
            this.thirdPartyNo = thirdPartyNo;
            this.paymentTime = LocalDateTime.now();
        } else {
            throw new RuntimeException("支付状态不允许成功操作");
        }
    }
    
    /**
     * 支付失败
     */
    public void payFailed(String reason) {
        if (status != null && status == 0) {
            this.status = 2;
            this.statusText = "支付失败";
            this.failureReason = reason;
        } else {
            throw new RuntimeException("支付状态不允许失败操作");
        }
    }
    
    /**
     * 退款
     */
    public void refund() {
        if (status != null && status == 1) {
            this.status = 3;
            this.statusText = "已退款";
        } else {
            throw new RuntimeException("支付状态不允许退款操作");
        }
    }
}
