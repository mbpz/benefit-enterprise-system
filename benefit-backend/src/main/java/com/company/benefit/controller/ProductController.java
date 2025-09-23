package com.company.benefit.controller;

import com.company.benefit.model.Product;
import com.company.benefit.service.ProductService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 创建商品
     */
    @PostMapping("/create")
    public ApiResponse<Product> createProduct(@RequestBody Product product) {
        return ApiResponse.success(productService.createProduct(product));
    }

    /**
     * 更新商品
     */
    @PostMapping("/update")
    public ApiResponse<Product> updateProduct(@RequestBody Product product) {
        return ApiResponse.success(productService.updateProduct(product.getId(), product));
    }

    /**
     * 商品上下架
     */
    @PostMapping("/toggle-status")
    public ApiResponse<Void> toggleStatus(@RequestBody ProductStatusRequest request) {
        productService.toggleProductStatus(request.getId(), request.getStatus());
        return ApiResponse.success();
    }

    /**
     * 获取商品列表（复杂查询改为POST）
     */
    @PostMapping("/list")
    public ApiResponse<List<Product>> getProductList(@RequestBody ProductQueryRequest request) {
        return ApiResponse.success(
            productService.getProductList(request.getCategoryId(), request.getKeyword(), request.getStatus())
        );
    }

    /**
     * 获取商品详情
     */
    @PostMapping("/detail")
    public ApiResponse<Product> getProductDetail(@RequestBody ProductDetailRequest request) {
        return ApiResponse.success(productService.getProductDetail(request.getId()));
    }

    // 请求对象类
    public static class ProductStatusRequest {
        private Long id;
        private Integer status;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }

    public static class ProductQueryRequest {
        private Long categoryId;
        private String keyword;
        private Integer status;
        
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getKeyword() { return keyword; }
        public void setKeyword(String keyword) { this.keyword = keyword; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }

    public static class ProductDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}