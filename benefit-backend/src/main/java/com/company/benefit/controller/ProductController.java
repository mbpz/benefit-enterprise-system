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
    @PostMapping
    public ApiResponse<Product> createProduct(@RequestBody Product product) {
        return ApiResponse.success(productService.createProduct(product));
    }

    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(
            @PathVariable Long id, 
            @RequestBody Product product) {
        return ApiResponse.success(productService.updateProduct(id, product));
    }

    /**
     * 商品上下架
     */
    @PatchMapping("/{id}/status")
    public ApiResponse<Void> toggleStatus(
            @PathVariable Long id, 
            @RequestParam Integer status) {
        productService.toggleProductStatus(id, status);
        return ApiResponse.success();
    }

    /**
     * 获取商品列表
     */
    @GetMapping
    public ApiResponse<List<Product>> getProductList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(
            productService.getProductList(categoryId, keyword, status)
        );
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Product> getProductDetail(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }
}