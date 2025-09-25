package com.company.benefit.mall.gateway.infrastructure.client;

import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.application.dto.OrderQueryRequest;
import com.company.benefit.order.domain.entity.Order;
import com.company.benefit.shared.dubbo.OrderDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 订单服务Dubbo客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderDubboClient {
    
    @DubboReference
    private OrderDubboService orderDubboService;
    
    /**
     * 创建订单
     */
    public Order createOrder(OrderCreateRequest request) {
        log.info("调用订单服务创建订单: userId={}", request.getUserId());
        return orderDubboService.createOrder(request);
    }
    
    /**
     * 获取订单列表
     */
    public List<Order> getOrderList(OrderQueryRequest request) {
        log.info("调用订单服务获取订单列表: userId={}", request.getUserId());
        return orderDubboService.getOrderList(request);
    }
    
    /**
     * 根据ID获取订单
     */
    public Order getOrderById(Long id) {
        log.info("调用订单服务获取订单详情: id={}", id);
        return orderDubboService.getOrderById(id);
    }
    
    /**
     * 取消订单
     */
    public boolean cancelOrder(Long orderId) {
        log.info("调用订单服务取消订单: orderId={}", orderId);
        return orderDubboService.cancelOrder(orderId);
    }
}
