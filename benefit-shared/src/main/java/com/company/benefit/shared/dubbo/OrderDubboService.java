package com.company.benefit.shared.dubbo;

import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.application.dto.OrderQueryRequest;
import com.company.benefit.order.domain.entity.Order;

import java.util.List;

/**
 * 订单服务Dubbo接口
 */
public interface OrderDubboService {
    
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
     * 取消订单
     */
    boolean cancelOrder(Long orderId);
}
