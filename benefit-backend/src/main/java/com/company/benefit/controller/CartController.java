package com.company.benefit.controller;

import com.company.benefit.model.CartItem;
import com.company.benefit.service.CartService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取购物车列表
     */
    @GetMapping
    public ApiResponse<List<CartItem>> getCartList(@RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(cartService.getCartList(openid));
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping
    public ApiResponse<Void> addToCart(
            @RequestBody CartItemRequest request,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        cartService.addToCart(openid, request.getProductId(), request.getQuantity());
        return ApiResponse.success();
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/{productId}")
    public ApiResponse<Void> updateQuantity(
            @PathVariable Long productId,
            @RequestBody UpdateQuantityRequest request,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        cartService.updateQuantity(openid, productId, request.getQuantity());
        return ApiResponse.success();
    }

    /**
     * 从购物车移除商品
     */
    @DeleteMapping("/{productId}")
    public ApiResponse<Void> removeFromCart(
            @PathVariable Long productId,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        cartService.removeFromCart(openid, productId);
        return ApiResponse.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public ApiResponse<Void> clearCart(@RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        cartService.clearCart(openid);
        return ApiResponse.success();
    }

    /**
     * 从token中提取openid（简化实现）
     */
    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}

/**
 * 购物车请求对象
 */
class CartItemRequest {
    private Long productId;
    private Integer quantity;
    
    // getter and setter
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

class UpdateQuantityRequest {
    private Integer quantity;
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}