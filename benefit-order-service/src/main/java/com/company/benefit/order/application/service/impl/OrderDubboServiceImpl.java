package com.company.benefit.order.application.service.impl;

import com.company.benefit.shared.dubbo.OrderDubboService;
import com.company.benefit.shared.dto.OrderQueryRequest;
import com.company.benefit.shared.dto.OrderQueryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * 订单服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = OrderDubboService.class)
@RequiredArgsConstructor
public class OrderDubboServiceImpl implements OrderDubboService {
    
    @Override
    public OrderQueryResponse queryOrders(OrderQueryRequest request) {
        log.info("Dubbo调用查询订单列表: {}", request);
        
        // 创建响应对象
        OrderQueryResponse response = new OrderQueryResponse();
        response.setOrders(java.util.Collections.emptyList());
        response.setTotal(0L);
        response.setPageNum(request.getPageNum());
        response.setPageSize(request.getPageSize());
        
        return response;
    }
    
    @Override
    public Object getOrderById(Long orderId) {
        log.info("Dubbo调用获取订单详情: orderId={}", orderId);
        // TODO: 实现获取订单详情逻辑
        return null;
    }
}
