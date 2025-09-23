package com.company.benefit.controller;

import com.company.benefit.model.Order;
import com.company.benefit.model.OrderCreateRequest;
import com.company.benefit.service.OrderService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public ApiResponse<Order> createOrder(@RequestBody OrderCreateRequestWrapper request) {
        String openid = extractOpenidFromToken(request.getToken());
        Order order = orderService.createOrder(openid, request.getOrderRequest());
        return ApiResponse.success(order);
    }

    /**
     * 获取订单详情（改为POST）
     */
    @PostMapping("/detail")
    public ApiResponse<Order> getOrderDetail(@RequestBody OrderDetailRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        Order order = orderService.getOrderDetail(request.getOrderNo());
        if (order == null || !order.getUserOpenid().equals(openid)) {
            return ApiResponse.error("订单不存在");
        }
        return ApiResponse.success(order);
    }

    /**
     * 获取用户订单列表（改为POST）
     */
    @PostMapping("/list")
    public ApiResponse<java.util.List<Order>> getUserOrders(@RequestBody OrderListRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(orderService.getUserOrders(openid));
    }

    /**
     * 取消订单（改为POST）
     */
    @PostMapping("/cancel")
    public ApiResponse<Void> cancelOrder(@RequestBody OrderCancelRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        orderService.cancelOrder(request.getOrderNo(), openid);
        return ApiResponse.success();
    }

    // 请求对象类
    public static class OrderCreateRequestWrapper {
        private String token;
        private OrderCreateRequest orderRequest;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public OrderCreateRequest getOrderRequest() { return orderRequest; }
        public void setOrderRequest(OrderCreateRequest orderRequest) { this.orderRequest = orderRequest; }
    }

    public static class OrderDetailRequest {
        private String token;
        private String orderNo;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    }

    public static class OrderListRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class OrderCancelRequest {
        private String token;
        private String orderNo;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    }

    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}