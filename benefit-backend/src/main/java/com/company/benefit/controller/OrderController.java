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
    @PostMapping
    public ApiResponse<Order> createOrder(
            @RequestBody OrderCreateRequest request,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        Order order = orderService.createOrder(openid, request);
        return ApiResponse.success(order);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderNo}")
    public ApiResponse<Order> getOrderDetail(
            @PathVariable String orderNo,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        Order order = orderService.getOrderDetail(orderNo);
        if (order == null || !order.getUserOpenid().equals(openid)) {
            return ApiResponse.error("订单不存在");
        }
        return ApiResponse.success(order);
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping
    public ApiResponse<java.util.List<Order>> getUserOrders(
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(orderService.getUserOrders(openid));
    }

    /**
     * 取消订单
     */
    @PatchMapping("/{orderNo}/cancel")
    public ApiResponse<Void> cancelOrder(
            @PathVariable String orderNo,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        orderService.cancelOrder(orderNo, openid);
        return ApiResponse.success();
    }

    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}