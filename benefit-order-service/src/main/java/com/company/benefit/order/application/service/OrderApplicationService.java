package com.company.benefit.order.application.service;

import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.domain.entity.Order;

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
    List<Order> getOrderList(Long userId, String status, Integer pageNum, Integer pageSize);
    
    /**
     * 根据ID获取订单
     */
    Order getOrderById(Long orderId);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long orderId);
    
    /**
     * 确认收货
     */
    void confirmOrder(Long orderId);
    
    /**
     * 支付订单
     */
    void payOrder(Long orderId);
    
    /**
     * 发货
     */
    void shipOrder(Long orderId);
}
