package com.company.benefit.modules.order.application.service;

import com.company.benefit.modules.order.application.dto.OrderCreateRequest;
import com.company.benefit.modules.order.application.dto.OrderQueryRequest;
import com.company.benefit.modules.order.domain.entity.Order;

import java.util.List;

/**
 * 订单应用服务
 */
public interface OrderApplicationService {
    
    /**
     * 创建订单
     */
    Order createOrder(OrderCreateRequest request);
    
    /**
     * 获取订单列表
     */
    List<Order> getOrderList(OrderQueryRequest request);
    
    /**
     * 根据ID获取订单
     */
    Order getOrderById(Long id);
    
    /**
     * 支付订单
     */
    void payOrder(Long id);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long id);
    
    /**
     * 发货
     */
    void shipOrder(Long id);
    
    /**
     * 确认收货
     */
    void confirmOrder(Long id);
}
