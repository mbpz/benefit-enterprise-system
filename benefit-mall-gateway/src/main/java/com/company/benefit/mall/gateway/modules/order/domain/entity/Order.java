package com.company.benefit.mall.gateway.modules.order.domain.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单领域实体
 */
@Data
public class Order {
    
    private Long id;
    
    private String orderNo;
    
    private Long userId;
    
    private List<OrderItem> orderItems;
    
    private BigDecimal totalAmount;
    
    private BigDecimal shippingAmount;
    
    private BigDecimal discountAmount;
    
    private BigDecimal payAmount;
    
    private Integer status; // 0:待支付, 1:已支付, 2:已发货, 3:已完成, 4:已取消
    
    private String statusText;
    
    private String paymentMethod;
    
    private String paymentNo;
    
    private LocalDateTime paymentTime;
    
    private LocalDateTime deliveryTime;
    
    private LocalDateTime receiveTime;
    
    private String shippingAddress;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String remark;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 计算订单总金额
     */
    public void calculateTotalAmount() {
        if (orderItems != null) {
            totalAmount = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            totalAmount = BigDecimal.ZERO;
        }
    }
    
    /**
     * 计算实付金额
     */
    public void calculatePayAmount() {
        payAmount = totalAmount.add(shippingAmount).subtract(discountAmount);
    }
    
    /**
     * 判断订单是否可以支付
     */
    public boolean canPay() {
        return status != null && status == 0;
    }
    
    /**
     * 判断订单是否可以取消
     */
    public boolean canCancel() {
        return status != null && (status == 0 || status == 1);
    }
    
    /**
     * 判断订单是否可以发货
     */
    public boolean canShip() {
        return status != null && status == 1;
    }
    
    /**
     * 判断订单是否可以确认收货
     */
    public boolean canReceive() {
        return status != null && status == 2;
    }
    
    /**
     * 支付订单
     */
    public void pay(String paymentMethod, String paymentNo) {
        if (canPay()) {
            this.status = 1;
            this.statusText = "已支付";
            this.paymentMethod = paymentMethod;
            this.paymentNo = paymentNo;
            this.paymentTime = LocalDateTime.now();
        } else {
            throw new RuntimeException("订单状态不允许支付");
        }
    }
    
    /**
     * 取消订单
     */
    public void cancel() {
        if (canCancel()) {
            this.status = 4;
            this.statusText = "已取消";
        } else {
            throw new RuntimeException("订单状态不允许取消");
        }
    }
    
    /**
     * 发货
     */
    public void ship() {
        if (canShip()) {
            this.status = 2;
            this.statusText = "已发货";
            this.deliveryTime = LocalDateTime.now();
        } else {
            throw new RuntimeException("订单状态不允许发货");
        }
    }
    
    /**
     * 确认收货
     */
    public void receive() {
        if (canReceive()) {
            this.status = 3;
            this.statusText = "已完成";
            this.receiveTime = LocalDateTime.now();
        } else {
            throw new RuntimeException("订单状态不允许确认收货");
        }
    }
}
