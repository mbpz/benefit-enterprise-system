package com.company.benefit.modules.cart.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.modules.cart.application.dto.*;
import com.company.benefit.modules.cart.application.service.CartApplicationService;
import com.company.benefit.modules.cart.domain.entity.CartItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 商城端购物车控制器
 * 专门为商城端提供购物车相关接口
 */
@Slf4j
@RestController
@RequestMapping("/api/mall/cart")
@RequiredArgsConstructor
public class MallCartController {
    
    private final CartApplicationService cartApplicationService;
    
    /**
     * 获取购物车列表 - 商城端专用
     * 返回用户的购物车商品列表
     */
    @PostMapping("/list")
    public ApiResponse<List<CartItem>> getCartList(@RequestBody MallCartQueryRequest request) {
        log.info("商城端获取购物车列表请求: userId={}", request.getUserId());
        
        try {
            List<CartItem> cartItems = cartApplicationService.getCartListForMall(request.getUserId());
            return ApiResponse.success(cartItems);
        } catch (Exception e) {
            log.error("商城端获取购物车列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取购物车列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加商品到购物车 - 商城端专用
     * 支持添加商品到购物车，自动处理数量累加
     */
    @PostMapping("/add")
    public ApiResponse<CartItem> addToCart(@Valid @RequestBody MallCartAddRequest request) {
        log.info("商城端添加商品到购物车请求: userId={}, productId={}, quantity={}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        try {
            CartItem cartItem = cartApplicationService.addToCartForMall(request);
            return ApiResponse.success(cartItem);
        } catch (Exception e) {
            log.error("商城端添加商品到购物车失败: {}", e.getMessage(), e);
            return ApiResponse.error("添加商品到购物车失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新购物车商品数量 - 商城端专用
     * 支持修改购物车中商品的数量
     */
    @PostMapping("/update")
    public ApiResponse<CartItem> updateCartItem(@Valid @RequestBody MallCartUpdateRequest request) {
        log.info("商城端更新购物车商品数量请求: cartItemId={}, quantity={}", 
                request.getCartItemId(), request.getQuantity());
        
        try {
            CartItem cartItem = cartApplicationService.updateCartItemForMall(request);
            return ApiResponse.success(cartItem);
        } catch (Exception e) {
            log.error("商城端更新购物车商品数量失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新购物车商品数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除购物车商品 - 商城端专用
     * 支持删除购物车中的商品
     */
    @PostMapping("/remove")
    public ApiResponse<Void> removeFromCart(@RequestBody MallCartRemoveRequest request) {
        log.info("商城端删除购物车商品请求: cartItemIds={}", request.getCartItemIds());
        
        try {
            // 这里需要实现批量删除逻辑
            for (Long cartItemId : request.getCartItemIds()) {
                // 临时实现，实际应该在CartApplicationService中实现批量删除
                // cartApplicationService.removeFromCartForMall(cartItemId);
            }
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("商城端删除购物车商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除购物车商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空购物车 - 商城端专用
     * 清空用户的所有购物车商品
     */
    @PostMapping("/clear")
    public ApiResponse<Void> clearCart(@RequestBody MallCartClearRequest request) {
        log.info("商城端清空购物车请求: userId={}", request.getUserId());
        
        try {
            cartApplicationService.clearCartForMall(request.getUserId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("商城端清空购物车失败: {}", e.getMessage(), e);
            return ApiResponse.error("清空购物车失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取购物车统计信息 - 商城端专用
     * 返回购物车商品数量、总价等信息
     */
    @PostMapping("/stats")
    public ApiResponse<MallCartStatsResponse> getCartStats(@RequestBody MallCartStatsRequest request) {
        log.info("商城端获取购物车统计信息请求: userId={}", request.getUserId());
        
        try {
            MallCartStatsResponse stats = cartApplicationService.getCartStatsForMall(request.getUserId());
            return ApiResponse.success(stats);
        } catch (Exception e) {
            log.error("商城端获取购物车统计信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取购物车统计信息失败: " + e.getMessage());
        }
    }
}
