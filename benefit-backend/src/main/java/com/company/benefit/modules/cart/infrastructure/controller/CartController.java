package com.company.benefit.modules.cart.infrastructure.controller;

import com.company.benefit.modules.cart.application.dto.CartItemCreateRequest;
import com.company.benefit.modules.cart.application.dto.CartItemDeleteRequest;
import com.company.benefit.modules.cart.application.dto.CartItemQueryRequest;
import com.company.benefit.modules.cart.application.dto.CartItemUpdateRequest;
import com.company.benefit.modules.cart.application.service.CartApplicationService;
import com.company.benefit.modules.cart.domain.entity.CartItem;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 购物车控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    
    private final CartApplicationService cartApplicationService;
    
    /**
     * 获取购物车列表
     */
    @PostMapping("/list")
    public ApiResponse<List<CartItem>> getCartItems(@Valid @RequestBody CartItemQueryRequest request) {
        List<CartItem> cartItems = cartApplicationService.getCartItems(request);
        return ApiResponse.success(cartItems);
    }
    
    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    public ApiResponse<CartItem> addToCart(@Valid @RequestBody CartItemCreateRequest request) {
        CartItem cartItem = cartApplicationService.addToCart(request);
        return ApiResponse.success(cartItem);
    }
    
    /**
     * 更新购物车项数量
     */
    @PostMapping("/update")
    public ApiResponse<CartItem> updateCartItem(@Valid @RequestBody CartItemUpdateRequest request) {
        CartItem cartItem = cartApplicationService.updateCartItem(request);
        return ApiResponse.success(cartItem);
    }
    
    /**
     * 从购物车删除
     */
    @PostMapping("/remove")
    public ApiResponse<Void> removeFromCart(@Valid @RequestBody CartItemDeleteRequest request) {
        cartApplicationService.removeFromCart(request);
        return ApiResponse.success();
    }
    
    /**
     * 清空购物车
     */
    @PostMapping("/clear")
    public ApiResponse<Void> clearCart(@RequestBody ClearCartRequest request) {
        cartApplicationService.clearCart(request.getUserId());
        return ApiResponse.success();
    }
    
    /**
     * 清空购物车请求
     */
    public static class ClearCartRequest {
        private String userId;
        
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }
}
