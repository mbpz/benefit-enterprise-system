package com.company.benefit.order.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.application.service.OrderApplicationService;
import com.company.benefit.order.domain.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderApplicationService orderApplicationService;
    
    /**
     * 创建订单
     */
    @PostMapping
    public ApiResponse<Order> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        log.info("创建订单请求: userId={}, items={}", request.getUserId(), request.getItems().size());
        
        Order order = orderApplicationService.createOrder(request);
        return ApiResponse.success(order);
    }
    
    /**
     * 获取订单列表
     */
    @PostMapping("/user/{userId}")
    public ApiResponse<List<Order>> getOrderList(@PathVariable Long userId,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "20") Integer pageSize) {
        log.info("获取订单列表请求: userId={}, status={}, pageNum={}, pageSize={}", 
                userId, status, pageNum, pageSize);
        
        List<Order> orders = orderApplicationService.getOrderList(userId, status, pageNum, pageSize);
        return ApiResponse.success(orders);
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public ApiResponse<Order> getOrderDetail(@PathVariable Long orderId) {
        log.info("获取订单详情请求: orderId={}", orderId);
        
        Order order = orderApplicationService.getOrderById(orderId);
        return ApiResponse.success(order);
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long orderId) {
        log.info("取消订单请求: orderId={}", orderId);
        
        orderApplicationService.cancelOrder(orderId);
        return ApiResponse.success();
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/{orderId}/confirm")
    public ApiResponse<Void> confirmOrder(@PathVariable Long orderId) {
        log.info("确认收货请求: orderId={}", orderId);
        
        orderApplicationService.confirmOrder(orderId);
        return ApiResponse.success();
    }
}
