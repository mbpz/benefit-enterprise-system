package com.company.benefit.order.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("orders")
public class Order {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 订单状态: pending, paid, shipped, delivered, cancelled, refunded
     */
    private String status;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 收货地址ID
     */
    private Long addressId;
    
    /**
     * 支付方式: wechat, alipay, balance
     */
    private String paymentMethod;
    
    /**
     * 支付时间
     */
    private LocalDateTime paidAt;
    
    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;
    
    /**
     * 收货时间
     */
    private LocalDateTime deliveredAt;
    
    /**
     * 取消时间
     */
    private LocalDateTime cancelledAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
