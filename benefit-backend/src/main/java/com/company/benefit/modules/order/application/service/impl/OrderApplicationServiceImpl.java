package com.company.benefit.modules.order.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.order.infrastructure.controller.OrderController;
import com.company.benefit.modules.order.application.service.OrderApplicationService;
import com.company.benefit.modules.order.domain.entity.Order;
import com.company.benefit.modules.order.domain.entity.OrderItem;
import com.company.benefit.modules.order.domain.repository.OrderRepository;
import com.company.benefit.modules.order.domain.repository.OrderItemRepository;
import com.company.benefit.modules.order.domain.service.OrderDomainService;
import com.company.benefit.modules.order.domain.event.OrderCreatedEvent;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.shared.domain.event.DomainEventPublisher;
import com.company.benefit.modules.shared.domain.exception.UserNotFoundException;
import com.company.benefit.modules.shared.domain.exception.ProductNotFoundException;
import com.company.benefit.modules.shared.domain.exception.InsufficientStockException;
import com.company.benefit.modules.shared.domain.exception.OrderStatusException;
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
@RequiredArgsConstructor
public class OrderApplicationServiceImpl implements OrderApplicationService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderDomainService orderDomainService;
    private final ProductApplicationService productApplicationService;
    private final DomainEventPublisher domainEventPublisher;
    
    @Override
    @Transactional
    public Order createOrder(OrderController.OrderCreateRequest request) {
        log.info("创建订单: userId={}, items={}", request.getUserId(), request.getItems().size());
        
        // 验证用户是否存在
        if (!orderDomainService.validateUser(request.getUserId())) {
            throw new UserNotFoundException("用户不存在: " + request.getUserId());
        }
        
        // 创建订单主表
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setOrderNo(generateOrderNo());
        order.setStatus(Order.OrderStatus.PENDING.getCode());
        order.setRemark(request.getRemark());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderController.OrderItemRequest itemRequest : request.getItems()) {
            // 获取商品信息
            com.company.benefit.modules.product.domain.entity.Product product = productApplicationService.getProductById(itemRequest.getProductId());
            if (product == null) {
                throw new ProductNotFoundException(itemRequest.getProductId());
            }
            
            // 检查库存
            if (!product.hasEnoughStock(itemRequest.getQuantity())) {
                throw new InsufficientStockException(product.getProductName(), 
                    itemRequest.getQuantity(), product.getStock());
            }
            
            // 创建订单项
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(itemRequest.getProductId());
            orderItem.setProductName(product.getProductName());
            orderItem.setProductImage(product.getImageUrl());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setCreatedAt(LocalDateTime.now());
            orderItem.setUpdatedAt(LocalDateTime.now());
            
            // 计算小计
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            
            // 保存订单项
            orderItemRepository.insert(orderItem);
        }
        
        // 设置订单金额
        order.setTotalAmount(totalAmount);
        // order.setPayAmount(totalAmount); // Order实体没有payAmount字段
        order.setShippingAmount(BigDecimal.ZERO);
        
        // 保存订单
        orderRepository.insert(order);
        
        // 扣减库存
        for (OrderController.OrderItemRequest itemRequest : request.getItems()) {
            productApplicationService.reduceStock(itemRequest.getProductId(), itemRequest.getQuantity());
        }
        
        // 发布订单创建事件
        OrderCreatedEvent event = new OrderCreatedEvent(order);
        domainEventPublisher.publish(event);
        
        log.info("创建订单成功: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        return order;
    }
    
    @Override
    public List<Order> getOrderList(OrderController.OrderQueryRequest request) {
        log.info("获取订单列表: userId={}", request.getUserId());
        
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", request.getUserId());
        
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        queryWrapper.orderByDesc("created_at");
        
        // 分页
        Page<Order> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Order> result = orderRepository.selectPage(page, queryWrapper);
        
        log.info("获取订单列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Order getOrderById(Long id) {
        log.info("获取订单详情: id={}", id);
        
        Order order = orderRepository.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        
        // 获取订单项
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", id);
        List<OrderItem> orderItems = orderItemRepository.selectList(queryWrapper);
        order.setOrderItems(orderItems);
        
        log.info("获取订单详情成功: orderNo={}", order.getOrderNo());
        return order;
    }
    
    @Override
    @Transactional
    public void payOrder(Long id) {
        log.info("支付订单: id={}", id);
        
        Order order = orderRepository.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        
        // 检查订单状态
        if (!order.canPay()) {
            throw new OrderStatusException("订单状态不允许支付", 
                Order.OrderStatus.fromCode(order.getStatus()).getDescription());
        }
        
        // 执行支付逻辑
        order.pay();
        orderRepository.updateById(order);
        
        log.info("支付订单成功: orderNo={}", order.getOrderNo());
    }
    
    @Override
    @Transactional
    public void cancelOrder(Long id) {
        log.info("取消订单: id={}", id);
        
        Order order = orderRepository.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        
        // 检查订单状态
        if (!order.canCancel()) {
            throw new OrderStatusException("订单状态不允许取消", 
                Order.OrderStatus.fromCode(order.getStatus()).getDescription());
        }
        
        // 执行取消逻辑
        order.cancel();
        orderRepository.updateById(order);
        
        // 恢复库存
        restoreStock(order);
        
        log.info("取消订单成功: orderNo={}", order.getOrderNo());
    }
    
    @Override
    @Transactional
    public void shipOrder(Long id) {
        log.info("发货: id={}", id);
        
        Order order = orderRepository.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        
        // 检查订单状态
        if (order.getStatus() != Order.OrderStatus.PAID.getCode()) {
            throw new OrderStatusException("订单状态不允许发货", 
                Order.OrderStatus.fromCode(order.getStatus()).getDescription());
        }
        
        // 执行发货逻辑
        order.setStatus(Order.OrderStatus.SHIPPED.getCode());
        order.setDeliveryTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("发货成功: orderNo={}", order.getOrderNo());
    }
    
    @Override
    @Transactional
    public void confirmOrder(Long id) {
        log.info("确认收货: id={}", id);
        
        Order order = orderRepository.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        
        // 检查订单状态
        if (order.getStatus() != Order.OrderStatus.SHIPPED.getCode()) {
            throw new OrderStatusException("订单状态不允许确认收货", 
                Order.OrderStatus.fromCode(order.getStatus()).getDescription());
        }
        
        // 执行确认收货逻辑
        order.setStatus(Order.OrderStatus.COMPLETED.getCode());
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("确认收货成功: orderNo={}", order.getOrderNo());
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    
    /**
     * 恢复库存
     */
    private void restoreStock(Order order) {
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", order.getId());
        List<OrderItem> orderItems = orderItemRepository.selectList(queryWrapper);
        
        for (OrderItem item : orderItems) {
            productApplicationService.increaseStock(item.getProductId(), item.getQuantity());
        }
    }
    
    // 请求对象类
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
}
