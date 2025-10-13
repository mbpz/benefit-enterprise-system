package com.company.benefit.mall.gateway.infrastructure.client;

import com.company.benefit.shared.dto.OrderQueryRequest;
import com.company.benefit.shared.dto.OrderQueryResponse;
import com.company.benefit.shared.dubbo.OrderDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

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
     * 获取订单列表
     */
    public OrderQueryResponse getOrderList(OrderQueryRequest request) {
        log.info("调用订单服务获取订单列表: userId={}", request.getUserId());
        return orderDubboService.queryOrders(request);
    }
    
    /**
     * 根据ID获取订单
     */
    public Object getOrderById(Long id) {
        log.info("调用订单服务获取订单详情: id={}", id);
        return orderDubboService.getOrderById(id);
    }
}
