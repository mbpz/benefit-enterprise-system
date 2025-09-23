package com.company.benefit.modules.order.infrastructure.event;

import com.company.benefit.modules.order.domain.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 订单创建事件监听器
 */
@Slf4j
@Component
public class OrderCreatedEventListener {
    
    /**
     * 处理订单创建事件
     */
    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("处理订单创建事件: orderId={}, orderNo={}, userId={}, totalAmount={}", 
                event.getOrderId(), event.getOrderNo(), event.getUserId(), event.getTotalAmount());
        
        try {
            // 扣减库存
            reduceStock(event);
            
            // 发送订单确认通知
            sendOrderConfirmation(event);
            
            // 记录订单创建日志
            recordOrderLog(event);
            
            // 更新用户统计信息
            updateUserStatistics(event);
            
        } catch (Exception e) {
            log.error("处理订单创建事件失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 扣减库存
     */
    private void reduceStock(OrderCreatedEvent event) {
        log.info("扣减商品库存: orderId={}", event.getOrderId());
        
        // 这里可以调用商品服务扣减库存
        // 例如：productService.reduceStock(orderItems);
    }
    
    /**
     * 发送订单确认通知
     */
    private void sendOrderConfirmation(OrderCreatedEvent event) {
        log.info("发送订单确认通知: orderId={}, userId={}", event.getOrderId(), event.getUserId());
        
        // 这里可以发送邮件、短信或其他通知
        // 例如：发送订单确认邮件给用户
    }
    
    /**
     * 记录订单创建日志
     */
    private void recordOrderLog(OrderCreatedEvent event) {
        log.info("记录订单创建日志: orderId={}, orderNo={}, userId={}, time={}", 
                event.getOrderId(), event.getOrderNo(), event.getUserId(), event.getOccurredOn());
        
        // 这里可以保存到数据库或日志文件
        // 例如：保存到订单日志表
    }
    
    /**
     * 更新用户统计信息
     */
    private void updateUserStatistics(OrderCreatedEvent event) {
        log.info("更新用户统计信息: userId={}", event.getUserId());
        
        // 这里可以更新用户的订单统计信息
        // 例如：更新用户总订单数、总消费金额等
    }
}
