package com.company.benefit.order.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.order.application.dto.OrderCreateRequest;
import com.company.benefit.order.application.service.OrderApplicationService;
import com.company.benefit.order.domain.entity.Order;
import com.company.benefit.order.domain.entity.OrderItem;
import com.company.benefit.order.domain.repository.OrderRepository;
import com.company.benefit.order.domain.repository.OrderItemRepository;
import com.company.benefit.order.infrastructure.client.ProductServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 订单应用服务实现
 */
@Slf4j
@Service
// @RequiredArgsConstructor // 临时禁用以解决依赖问题
public class OrderApplicationServiceImpl implements OrderApplicationService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    // private final ProductServiceClient productServiceClient; // 临时禁用以解决依赖问题
    
    // 手动构造函数，移除ProductServiceClient依赖
    public OrderApplicationServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }
    
    @Override
    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        log.info("创建订单: userId={}, items={}", request.getUserId(), request.getItems().size());
        
        // 创建订单主表
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(request.getUserId());
        order.setStatus("pending");
        order.setAddressId(request.getAddressId());
        order.setRemark(request.getRemark());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderCreateRequest.OrderItemRequest itemRequest : request.getItems()) {
            // 调用商品服务获取商品信息
            // Product product = productServiceClient.getProductById(itemRequest.getProductId());
            
            // 创建订单商品
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(itemRequest.getProductId());
            orderItem.setQuantity(itemRequest.getQuantity());
            // orderItem.setProductName(product.getProductName());
            // orderItem.setProductImage(product.getImageUrl());
            // orderItem.setProductPrice(product.getPrice());
            // orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
            orderItem.setCreatedAt(LocalDateTime.now());
            orderItem.setUpdatedAt(LocalDateTime.now());
            
            // totalAmount = totalAmount.add(orderItem.getSubtotal());
        }
        
        order.setTotalAmount(totalAmount);
        
        // 保存订单
        orderRepository.insert(order);
        
        // 保存订单商品
        for (OrderCreateRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(itemRequest.getProductId());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setCreatedAt(LocalDateTime.now());
            orderItem.setUpdatedAt(LocalDateTime.now());
            orderItemRepository.insert(orderItem);
        }
        
        log.info("创建订单成功: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        return order;
    }
    
    @Override
    public List<Order> getOrderList(Long userId, String status, Integer pageNum, Integer pageSize) {
        log.info("获取订单列表: userId={}, status={}, pageNum={}, pageSize={}", 
                userId, status, pageNum, pageSize);
        
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");
        
        Page<Order> page = new Page<>(pageNum, pageSize);
        Page<Order> result = orderRepository.selectPage(page, queryWrapper);
        
        log.info("获取订单列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Order getOrderById(Long orderId) {
        log.info("获取订单详情: orderId={}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        log.info("获取订单详情成功: orderId={}, orderNo={}", orderId, order.getOrderNo());
        return order;
    }
    
    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        log.info("取消订单: orderId={}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        order.setStatus("cancelled");
        order.setCancelledAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        // 恢复库存
        // 这里可以调用商品服务恢复库存
        
        log.info("取消订单成功: orderId={}", orderId);
    }
    
    @Override
    @Transactional
    public void confirmOrder(Long orderId) {
        log.info("确认收货: orderId={}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"shipped".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许确认收货");
        }
        
        order.setStatus("delivered");
        order.setDeliveredAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("确认收货成功: orderId={}", orderId);
    }
    
    @Override
    @Transactional
    public void payOrder(Long orderId) {
        log.info("支付订单: orderId={}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许支付");
        }
        
        order.setStatus("paid");
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("支付订单成功: orderId={}", orderId);
    }
    
    @Override
    @Transactional
    public void shipOrder(Long orderId) {
        log.info("发货: orderId={}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!"paid".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许发货");
        }
        
        order.setStatus("shipped");
        order.setShippedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("发货成功: orderId={}", orderId);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
