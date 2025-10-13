package com.company.benefit.mall.gateway.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import com.company.benefit.mall.gateway.infrastructure.client.ProductDubboClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 商品API控制器 - 匹配前端调用路径
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductApiController {
    
    private final ProductDubboClient productDubboClient;
    
    /**
     * 获取商品列表 - 匹配前端调用 /api/products/list
     */
    @PostMapping("/list")
    public ApiResponse<ProductQueryResponse> getProductList(@RequestBody ProductQueryRequest request) {
        log.info("获取商品列表: {}", request);
        try {
            ProductQueryResponse response = productDubboClient.getProductList(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取商品列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取商品详情
     */
    @PostMapping("/detail")
    public ApiResponse<Object> getProductDetail(@RequestBody Long productId) {
        log.info("获取商品详情: productId={}", productId);
        try {
            Object product = productDubboClient.getProductById(productId);
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("获取商品详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类下的可用商品
     */
    @PostMapping("/available")
    public ApiResponse<Object> getAvailableProducts(@RequestBody Long categoryId) {
        log.info("获取分类下的可用商品: categoryId={}", categoryId);
        try {
            Object products = productDubboClient.getAvailableProducts(categoryId);
            return ApiResponse.success(products);
        } catch (Exception e) {
            log.error("获取可用商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取可用商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据商品编码搜索商品
     */
    @PostMapping("/search")
    public ApiResponse<Object> searchProducts(@RequestBody String productCode) {
        log.info("搜索商品: productCode={}", productCode);
        try {
            Object products = productDubboClient.searchProducts(productCode);
            return ApiResponse.success(products);
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("搜索商品失败: " + e.getMessage());
        }
    }
}
