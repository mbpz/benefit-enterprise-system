package com.company.benefit.modules.order.domain.service;

import com.company.benefit.modules.order.domain.entity.Order;

/**
 * 订单领域服务
 */
public interface OrderDomainService {
    
    /**
     * 验证用户是否存在
     */
    boolean validateUser(Long userId);
    
    /**
     * 验证订单状态转换
     */
    boolean canChangeStatus(Order order, Integer newStatus);
    
    /**
     * 计算订单金额
     */
    void calculateOrderAmount(Order order);
}
