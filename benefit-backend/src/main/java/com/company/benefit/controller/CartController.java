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
    @PostMapping("/list")
    public ApiResponse<List<CartItem>> getCartList(@RequestBody CartListRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(cartService.getCartList(openid));
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public ApiResponse<Void> addToCart(@RequestBody CartItemRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        cartService.addToCart(openid, request.getProductId(), request.getQuantity());
        return ApiResponse.success();
    }

    /**
     * 更新购物车商品数量
     */
    @PostMapping("/update-quantity")
    public ApiResponse<Void> updateQuantity(@RequestBody UpdateQuantityRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        cartService.updateQuantity(openid, request.getProductId(), request.getQuantity());
        return ApiResponse.success();
    }

    /**
     * 从购物车移除商品
     */
    @PostMapping("/remove")
    public ApiResponse<Void> removeFromCart(@RequestBody RemoveItemRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        cartService.removeFromCart(openid, request.getProductId());
        return ApiResponse.success();
    }

    /**
     * 清空购物车
     */
    @PostMapping("/clear")
    public ApiResponse<Void> clearCart(@RequestBody ClearCartRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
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

    // 请求对象类
    public static class CartListRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class CartItemRequest {
        private String token;
        private Long productId;
        private Integer quantity;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class UpdateQuantityRequest {
        private String token;
        private Long productId;
        private Integer quantity;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class RemoveItemRequest {
        private String token;
        private Long productId;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
    }

    public static class ClearCartRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}