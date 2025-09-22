package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.*;
import com.company.benefit.repository.OrderRepository;
import com.company.benefit.repository.ProductRepository;
import com.company.benefit.service.CartService;
import com.company.benefit.service.OrderService;
import com.company.benefit.service.ParticipantService;
import com.company.benefit.service.ProductService;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单服务实现（完善版 - 事务+超时处理）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final CartService cartService;
    private final ParticipantService participantService;
    private final RedisUtil redisUtil;

    @Override
    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        return createOrder(request.getUserId(), request);
    }

    @Override
    @Transactional
    public Order createOrder(String openid, OrderCreateRequest request) {
        // 1. 验证用户参与资格
        boolean hasPermission = participantService.validateParticipant(request.getProjectId(), request.getPhone());
        if (!hasPermission) {
            throw new BusinessException("无参与资格");
        }
        
        // 2. 验证商品库存
        List<OrderItem> orderItems = validateAndGetProducts(request.getItems());
        
        // 3. 计算订单金额
        BigDecimal totalAmount = calculateTotalAmount(orderItems);
        
        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserOpenid(openid);
        order.setProjectId(request.getProjectId());
        order.setTotalAmount(totalAmount);
        order.setStatus(1); // 待支付
        order.setAddressInfo(request.getAddress().toString());
        order.setCreatedAt(LocalDateTime.now());
        
        orderRepository.insert(order);
        
        // 5. 创建订单明细
        createOrderItems(order.getId(), orderItems);
        
        // 6. 扣减库存
        List<Long> productIds = orderItems.stream().map(OrderItem::getProductId).collect(Collectors.toList());
        List<Integer> quantities = orderItems.stream().map(OrderItem::getQuantity).collect(Collectors.toList());
        productService.batchUpdateStock(productIds, quantities);
        
        // 7. 清空购物车
        cartService.clearCart(openid);
        
        // 8. 设置订单超时取消任务（30分钟未支付自动取消）
        redisUtil.set("order:timeout:" + order.getOrderNo(), order.getId(), 1800); // 30分钟过期
        
        log.info("订单创建成功，订单号: {}, 用户OpenID: {}, 金额: {}", order.getOrderNo(), openid, totalAmount);
        
        return order;
    }

    /**
     * 定时任务：取消超时未支付订单（每5分钟执行一次）
     */
    @Scheduled(cron = "0 */5 * * * ?")
    @Transactional
    public void cancelTimeoutOrders() {
        Set<String> timeoutOrderKeys = redisUtil.keys("order:timeout:*");
        
        if (timeoutOrderKeys == null || timeoutOrderKeys.isEmpty()) {
            return;
        }
        
        for (String key : timeoutOrderKeys) {
            String orderNo = key.replace("order:timeout:", "");
            Long orderId = redisUtil.get(key, Long.class);
            
            if (orderId == null) {
                redisUtil.del(key);
                continue;
            }
            
            Order order = orderRepository.selectById(orderId);
            if (order == null || order.getStatus() != 1) { // 只处理待支付状态
                redisUtil.del(key);
                continue;
            }
            
            try {
                // 1. 更新订单状态为已取消
                order.setStatus(3); // 已取消
                orderRepository.updateById(order);
                
                // 2. 恢复库存
                List<OrderItem> orderItems = getOrderItems(orderId);
                List<Long> productIds = orderItems.stream().map(OrderItem::getProductId).collect(Collectors.toList());
                List<Integer> quantities = orderItems.stream().map(OrderItem::getQuantity).collect(Collectors.toList());
                
                // 恢复库存（这里简化处理，实际应调用专门的恢复库存方法）
                for (int i = 0; i < productIds.size(); i++) {
                    Product product = productRepository.selectById(productIds.get(i));
                    product.setStock(product.getStock() + quantities.get(i));
                    productRepository.updateById(product);
                    redisUtil.set("product:info:" + productIds.get(i), product, 3600);
                }
                
                log.info("订单超时取消成功，订单号: {}", orderNo);
                
            } catch (Exception e) {
                log.error("订单超时取消失败，订单号: {}", orderNo, e);
            } finally {
                // 删除超时标记
                redisUtil.del(key);
            }
        }
    }

    /**
     * 验证商品并获取商品信息
     */
    private List<OrderItem> validateAndGetProducts(List<OrderItemRequest> itemRequests) {
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (OrderItemRequest request : itemRequests) {
            Product product = productRepository.selectById(request.getProductId());
            
            if (product == null) {
                throw new BusinessException("商品不存在: " + request.getProductId());
            }
            
            if (product.getStatus() != 1) {
                throw new BusinessException("商品已下架: " + product.getProductName());
            }
            
            if (product.getStock() < request.getQuantity()) {
                throw new BusinessException("商品库存不足: " + product.getProductName());
            }
            
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getProductName());
            item.setPrice(product.getPrice());
            item.setQuantity(request.getQuantity());
            item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            
            orderItems.add(item);
        }
        
        return orderItems;
    }

    @Override
    public Order getOrderById(Long orderId) {
        return orderRepository.selectById(orderId);
    }

    @Override
    public Order getOrderDetail(String orderNo) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        return orderRepository.selectOne(queryWrapper);
    }

    @Override
    public List<Order> getUserOrders(String userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_openid", userId);
        queryWrapper.orderByDesc("created_at");
        return orderRepository.selectList(queryWrapper);
    }

    @Override
    public void updateOrderStatus(Long orderId, Integer status) {
        Order order = orderRepository.selectById(orderId);
        if (order != null) {
            order.setStatus(status);
            orderRepository.updateById(order);
        }
    }

    @Override
    public void cancelOrder(Long orderId) {
        updateOrderStatus(orderId, 3); // 3表示已取消
    }

    @Override
    public void cancelOrder(String userId, String orderNo) {
        Order order = getOrderDetail(orderNo);
        if (order != null && order.getUserOpenid().equals(userId)) {
            cancelOrder(order.getId());
        }
    }

    /**
     * 计算订单总金额
     */
    private BigDecimal calculateTotalAmount(List<OrderItem> orderItems) {
        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    /**
     * 创建订单明细
     */
    private void createOrderItems(Long orderId, List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            item.setOrderId(orderId);
            // 这里需要OrderItemRepository来保存，暂时简化处理
        }
    }

    /**
     * 获取订单明细
     */
    private List<OrderItem> getOrderItems(Long orderId) {
        // 这里需要OrderItemRepository来查询，暂时返回空列表
        return new ArrayList<>();
    }
}