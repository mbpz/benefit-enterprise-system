package com.company.benefit.service;

import com.company.benefit.model.Order;
import com.company.benefit.model.OrderCreateRequest;

import java.util.List;

public interface OrderService {
    Order createOrder(OrderCreateRequest request);
    Order createOrder(String userId, OrderCreateRequest request); // 重载方法
    
    Order getOrderById(Long orderId);
    Order getOrderDetail(String orderNo); // 添加缺失的方法
    
    List<Order> getUserOrders(String userId);
    
    void updateOrderStatus(Long orderId, Integer status);
    
    void cancelOrder(Long orderId);
    void cancelOrder(String userId, String orderNo); // 重载方法
}
