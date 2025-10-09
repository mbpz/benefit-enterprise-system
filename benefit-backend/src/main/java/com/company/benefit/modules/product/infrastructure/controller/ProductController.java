package com.company.benefit.modules.product.infrastructure.controller;

import com.company.benefit.modules.product.application.dto.ProductQueryRequest;
import com.company.benefit.modules.product.application.dto.ProductCreateRequest;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商品管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductApplicationService productApplicationService;

    /**
     * 查询商品列表
     */
    @PostMapping("/list")
    public ApiResponse<Object> getProductList(@Valid @RequestBody ProductQueryRequest request) {
        log.info("查询商品列表请求: {}", request);
        try {
            Object result = productApplicationService.queryProducts(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询商品列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询商品列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取商品详情
     */
    @PostMapping("/detail")
    public ApiResponse<Object> getProductDetail(@RequestBody Long productId) {
        log.info("获取商品详情请求: productId={}", productId);
        try {
            Object result = productApplicationService.getProductById(productId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取商品详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建商品
     */
    @PostMapping("/create")
    public ApiResponse<Object> createProduct(@Valid @RequestBody ProductCreateRequest request) {
        log.info("创建商品请求: {}", request);
        try {
            Object result = productApplicationService.createProduct(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("创建商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除商品
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteProduct(@RequestBody DeleteProductRequest request) {
        log.info("删除商品请求: productId={}", request.getId());
        try {
            productApplicationService.deleteProduct(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取可用商品（根据分类ID查询）
     */
    @PostMapping("/available")
    public ApiResponse<Object> getAvailableProducts(@RequestBody AvailableProductsRequest request) {
        log.info("获取可用商品请求: categoryId={}", request.getCategoryId());
        try {
            Object result = productApplicationService.getAvailableProducts(request.getCategoryId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取可用商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取可用商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据商品编码搜索商品
     */
    @PostMapping("/search")
    public ApiResponse<Object> searchProducts(@RequestBody ProductSearchRequest request) {
        log.info("搜索商品请求: productCode={}", request.getProductCode());
        try {
            Object result = productApplicationService.searchProducts(request.getProductCode());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("搜索商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除商品请求
     */
    public static class DeleteProductRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    /**
     * 获取可用商品请求
     */
    public static class AvailableProductsRequest {
        private Long categoryId;
        
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    }
    
    /**
     * 搜索商品请求
     */
    public static class ProductSearchRequest {
        private String productCode;
        
        public String getProductCode() { return productCode; }
        public void setProductCode(String productCode) { this.productCode = productCode; }
    }
}
