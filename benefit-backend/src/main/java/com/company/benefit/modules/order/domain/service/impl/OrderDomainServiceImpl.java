package com.company.benefit.modules.order.domain.service.impl;

import com.company.benefit.modules.order.domain.entity.Order;
import com.company.benefit.modules.order.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 订单领域服务实现
 */
@Service
public class OrderDomainServiceImpl implements OrderDomainService {
    
    @Override
    public boolean validateUser(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        
        // 这里可以添加更复杂的用户验证逻辑
        // 比如检查用户是否存在、是否激活等
        
        return true;
    }
    
    @Override
    public boolean canChangeStatus(Order order, Integer newStatus) {
        if (order == null || newStatus == null) {
            return false;
        }
        
        Integer currentStatus = order.getStatus();
        
        // 定义状态转换规则
        switch (currentStatus) {
            case 0: // 待付款
                return newStatus == 1 || newStatus == 4; // 可以支付或取消
            case 1: // 待发货
                return newStatus == 2 || newStatus == 4; // 可以发货或取消
            case 2: // 已发货
                return newStatus == 3; // 可以确认收货
            case 3: // 已完成
                return false; // 已完成状态不能转换
            case 4: // 已关闭
                return false; // 已关闭状态不能转换
            case 5: // 无效订单
                return false; // 无效订单不能转换
            default:
                return false;
        }
    }
    
    @Override
    public void calculateOrderAmount(Order order) {
        if (order == null || order.getOrderItems() == null) {
            return;
        }
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (com.company.benefit.modules.order.domain.entity.OrderItem orderItem : order.getOrderItems()) {
            BigDecimal itemTotal = orderItem.getProductPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }
        
        order.setTotalAmount(totalAmount);
    }
}
