package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.OrderQueryRequest;
import com.company.benefit.shared.dto.OrderQueryResponse;

/**
 * 订单服务Dubbo接口
 */
public interface OrderDubboService {
    
    /**
     * 查询订单列表
     */
    OrderQueryResponse queryOrders(OrderQueryRequest request);
    
    /**
     * 根据ID获取订单详情
     */
    Object getOrderById(Long orderId);
}
