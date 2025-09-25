package com.company.benefit.product.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.product.application.service.ProductApplicationService;
import com.company.benefit.product.domain.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductApplicationService productApplicationService;
    
    /**
     * 获取商品列表
     */
    @PostMapping("/list")
    public ApiResponse<List<Product>> getProductList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        log.info("获取商品列表请求: categoryId={}, keyword={}, pageNum={}, pageSize={}", 
                categoryId, keyword, pageNum, pageSize);
        
        List<Product> products = productApplicationService.getProductList(categoryId, keyword, pageNum, pageSize);
        return ApiResponse.success(products);
    }
    
    /**
     * 获取商品详情
     */
    @GetMapping("/{productId}")
    public ApiResponse<Product> getProductDetail(@PathVariable Long productId) {
        log.info("获取商品详情请求: productId={}", productId);
        
        Product product = productApplicationService.getProductById(productId);
        return ApiResponse.success(product);
    }
    
    /**
     * 检查库存
     */
    @PostMapping("/{productId}/stock/check")
    public ApiResponse<Boolean> checkStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        log.info("检查库存请求: productId={}, quantity={}", productId, quantity);
        
        boolean hasStock = productApplicationService.checkStock(productId, quantity);
        return ApiResponse.success(hasStock);
    }
}
