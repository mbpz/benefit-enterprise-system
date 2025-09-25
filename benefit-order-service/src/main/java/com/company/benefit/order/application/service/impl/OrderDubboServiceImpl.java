package com.company.benefit.order.application.service.impl;

import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.application.dto.OrderQueryRequest;
import com.company.benefit.order.application.service.OrderApplicationService;
import com.company.benefit.order.domain.entity.Order;
import com.company.benefit.shared.dubbo.OrderDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单服务Dubbo实现
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class OrderDubboServiceImpl implements OrderDubboService {
    
    private final OrderApplicationService orderApplicationService;
    
    @Override
    public Order createOrder(OrderCreateRequest request) {
        log.info("Dubbo调用创建订单: userId={}, items={}", request.getUserId(), request.getItems().size());
        return orderApplicationService.createOrder(request);
    }
    
    @Override
    public List<Order> getOrderList(OrderQueryRequest request) {
        log.info("Dubbo调用获取订单列表: userId={}", request.getUserId());
        return orderApplicationService.getOrderList(request);
    }
    
    @Override
    public Order getOrderById(Long id) {
        log.info("Dubbo调用获取订单详情: id={}", id);
        return orderApplicationService.getOrderById(id);
    }
    
    @Override
    public boolean cancelOrder(Long orderId) {
        log.info("Dubbo调用取消订单: orderId={}", orderId);
        // TODO: 实现取消订单逻辑
        return true;
    }
}
