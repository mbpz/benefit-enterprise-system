package com.company.benefit.modules.order.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.order.application.service.OrderApplicationService;
import com.company.benefit.modules.order.domain.entity.Order;
import com.company.benefit.modules.order.domain.entity.OrderItem;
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
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderApplicationService orderApplicationService;
    
    /**
     * 创建订单
     */
    @PostMapping
    public ApiResponse<Order> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        log.info("创建订单请求: userId={}", request.getUserId());
        
        try {
            Order order = orderApplicationService.createOrder(request);
            return ApiResponse.success(order);
        } catch (Exception e) {
            log.error("创建订单失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单列表
     */
    @PostMapping("/list")
    public ApiResponse<List<Order>> getOrderList(@RequestBody OrderQueryRequest request) {
        log.info("获取订单列表请求: userId={}", request.getUserId());
        
        try {
            List<Order> orders = orderApplicationService.getOrderList(request);
            return ApiResponse.success(orders);
        } catch (Exception e) {
            log.error("获取订单列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取订单列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情
     */
    @PostMapping("/detail")
    public ApiResponse<Order> getOrderById(@RequestBody OrderDetailRequest request) {
        log.info("获取订单详情请求: id={}", request.getId());
        
        try {
            Order order = orderApplicationService.getOrderById(request.getId());
            if (order == null) {
                return ApiResponse.error("订单不存在");
            }
            return ApiResponse.success(order);
        } catch (Exception e) {
            log.error("获取订单详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取订单详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 支付订单
     */
    @PostMapping("/pay")
    public ApiResponse<Void> payOrder(@RequestBody OrderPayRequest request) {
        log.info("支付订单请求: id={}", request.getId());
        
        try {
            orderApplicationService.payOrder(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("支付订单失败: {}", e.getMessage(), e);
            return ApiResponse.error("支付订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public ApiResponse<Void> cancelOrder(@RequestBody OrderCancelRequest request) {
        log.info("取消订单请求: id={}", request.getId());
        
        try {
            orderApplicationService.cancelOrder(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("取消订单失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 发货
     */
    @PostMapping("/ship")
    public ApiResponse<Void> shipOrder(@RequestBody OrderShipRequest request) {
        log.info("发货请求: id={}", request.getId());
        
        try {
            orderApplicationService.shipOrder(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("发货失败: {}", e.getMessage(), e);
            return ApiResponse.error("发货失败: " + e.getMessage());
        }
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/confirm")
    public ApiResponse<Void> confirmOrder(@RequestBody OrderConfirmRequest request) {
        log.info("确认收货请求: id={}", request.getId());
        
        try {
            orderApplicationService.confirmOrder(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("确认收货失败: {}", e.getMessage(), e);
            return ApiResponse.error("确认收货失败: " + e.getMessage());
        }
    }
    
    // 请求对象类
    public static class OrderCreateRequest {
        private Long userId;
        private List<OrderItemRequest> items;
        private String remark;
        
        // Getters and Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public List<OrderItemRequest> getItems() { return items; }
        public void setItems(List<OrderItemRequest> items) { this.items = items; }
        
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }
    
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
        
        // Getters and Setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
    
    public static class OrderQueryRequest {
        private Long userId;
        private Integer status;
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        
        // Getters and Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        
        public Integer getPageNum() { return pageNum; }
        public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
        
        public Integer getPageSize() { return pageSize; }
        public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    }
    
    public static class OrderDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class OrderPayRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class OrderCancelRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class OrderShipRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class OrderConfirmRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
