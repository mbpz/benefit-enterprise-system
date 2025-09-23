package com.company.benefit.modules.order.domain.event;

import com.company.benefit.modules.shared.domain.event.DomainEvent;
import com.company.benefit.modules.order.domain.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单创建事件
 */
@Data
public class OrderCreatedEvent implements DomainEvent {
    
    private String eventId;
    private String eventType;
    private LocalDateTime occurredOn;
    private int version;
    
    private Long orderId;
    private String orderNo;
    private Long userId;
    private BigDecimal totalAmount;
    
    public OrderCreatedEvent(Order order) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "OrderCreatedEvent";
        this.occurredOn = LocalDateTime.now();
        this.version = 1;
        
        this.orderId = order.getId();
        this.orderNo = order.getOrderNo();
        this.userId = order.getUserId();
        this.totalAmount = order.getTotalAmount();
    }
    
    @Override
    public String getEventId() {
        return eventId;
    }
    
    @Override
    public String getEventType() {
        return eventType;
    }
    
    @Override
    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
    
    @Override
    public int getVersion() {
        return version;
    }
}
