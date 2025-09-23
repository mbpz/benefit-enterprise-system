package com.company.benefit.modules.order.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order")
public class Order {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    
    private Long userId;
    
    private BigDecimal totalAmount;
    
    private BigDecimal shippingAmount;
    
    private Integer status;
    
    private String remark;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private LocalDateTime deliveryTime;
    
    private LocalDateTime receiveTime;
    
    // 订单项列表（非数据库字段）
    private List<OrderItem> orderItems;
    
    /**
     * 订单状态枚举
     */
    public enum OrderStatus {
        PENDING(0, "待支付"),
        PAID(1, "已支付"),
        SHIPPED(2, "已发货"),
        DELIVERED(3, "已送达"),
        COMPLETED(4, "已完成"),
        CANCELLED(5, "已取消"),
        REFUNDED(6, "已退款");
        
        private final int code;
        private final String description;
        
        OrderStatus(int code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public int getCode() { return code; }
        public String getDescription() { return description; }
        
        public static OrderStatus fromCode(int code) {
            for (OrderStatus status : values()) {
                if (status.code == code) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Invalid order status code: " + code);
        }
    }
    
    /**
     * 检查是否可以取消
     */
    public boolean canCancel() {
        return status == OrderStatus.PENDING.getCode();
    }
    
    /**
     * 检查是否可以支付
     */
    public boolean canPay() {
        return status == OrderStatus.PENDING.getCode();
    }
    
    /**
     * 检查是否可以发货
     */
    public boolean canShip() {
        return status == OrderStatus.PAID.getCode();
    }
    
    /**
     * 检查是否可以确认收货
     */
    public boolean canConfirmDelivery() {
        return status == OrderStatus.SHIPPED.getCode();
    }
    
    /**
     * 支付订单
     */
    public void pay() {
        if (!canPay()) {
            throw new IllegalStateException("订单状态不允许支付");
        }
        this.status = OrderStatus.PAID.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 取消订单
     */
    public void cancel() {
        if (!canCancel()) {
            throw new IllegalStateException("订单状态不允许取消");
        }
        this.status = OrderStatus.CANCELLED.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 发货
     */
    public void ship() {
        if (!canShip()) {
            throw new IllegalStateException("订单状态不允许发货");
        }
        this.status = OrderStatus.SHIPPED.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 确认收货
     */
    public void confirmDelivery() {
        if (!canConfirmDelivery()) {
            throw new IllegalStateException("订单状态不允许确认收货");
        }
        this.status = OrderStatus.DELIVERED.getCode();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 计算订单总金额
     */
    public BigDecimal calculateTotalAmount() {
        if (orderItems == null || orderItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
