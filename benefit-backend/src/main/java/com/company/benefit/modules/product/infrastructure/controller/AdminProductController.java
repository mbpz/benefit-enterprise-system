package com.company.benefit.modules.product.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.application.dto.*;
import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理端商品控制器
 * 专门为管理端提供完整的商品管理功能
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    
    private final ProductApplicationService productApplicationService;
    
    /**
     * 获取商品列表 - 管理端专用
     * 支持分页、筛选、排序等完整功能
     */
    @PostMapping("/list")
    public ApiResponse<AdminProductListResponse> getProductList(@RequestBody AdminProductQueryRequest request) {
        log.info("管理端获取商品列表请求: {}", request);
        
        try {
            AdminProductListResponse response = productApplicationService.getProductListForAdmin(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("管理端获取商品列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品详情 - 管理端专用
     * 包含完整的商品信息
     */
    @PostMapping("/detail")
    public ApiResponse<Product> getProductDetail(@RequestBody AdminProductDetailRequest request) {
        log.info("管理端获取商品详情请求: productId={}", request.getProductId());
        
        try {
            Product product = productApplicationService.getProductDetailForAdmin(request.getProductId());
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("管理端获取商品详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建商品 - 管理端专用
     * 支持完整的商品创建功能
     */
    @PostMapping("/create")
    public ApiResponse<Product> createProduct(@Valid @RequestBody AdminProductCreateRequest request) {
        log.info("管理端创建商品请求: {}", request.getProductName());
        
        try {
            Product product = productApplicationService.createProductForAdmin(request);
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("管理端创建商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新商品 - 管理端专用
     * 支持完整的商品更新功能
     */
    @PostMapping("/update")
    public ApiResponse<Product> updateProduct(@Valid @RequestBody AdminProductUpdateRequest request) {
        log.info("管理端更新商品请求: productId={}", request.getProductId());
        
        try {
            Product product = productApplicationService.updateProductForAdmin(request);
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("管理端更新商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除商品 - 管理端专用
     * 支持单个和批量删除
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteProduct(@RequestBody AdminProductDeleteRequest request) {
        log.info("管理端删除商品请求: productIds={}", request.getProductIds());
        
        try {
            productApplicationService.deleteProductForAdmin(request.getProductIds());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("管理端删除商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量上架商品 - 管理端专用
     */
    @PostMapping("/batch-onsale")
    public ApiResponse<Void> batchPutOnSale(@RequestBody AdminProductBatchRequest request) {
        log.info("管理端批量上架商品请求: productIds={}", request.getProductIds());
        
        try {
            productApplicationService.batchPutOnSaleForAdmin(request.getProductIds());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("管理端批量上架商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量上架商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量下架商品 - 管理端专用
     */
    @PostMapping("/batch-offsale")
    public ApiResponse<Void> batchTakeOffSale(@RequestBody AdminProductBatchRequest request) {
        log.info("管理端批量下架商品请求: productIds={}", request.getProductIds());
        
        try {
            productApplicationService.batchTakeOffSaleForAdmin(request.getProductIds());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("管理端批量下架商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量下架商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量调整库存 - 管理端专用
     */
    @PostMapping("/batch-stock")
    public ApiResponse<Void> batchAdjustStock(@Valid @RequestBody AdminProductStockRequest request) {
        log.info("管理端批量调整库存请求: productIds={}, operation={}, quantity={}", 
                request.getProductIds(), request.getOperation(), request.getQuantity());
        
        try {
            productApplicationService.batchAdjustStockForAdmin(request);
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("管理端批量调整库存失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量调整库存失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品统计信息 - 管理端专用
     */
    @PostMapping("/stats")
    public ApiResponse<AdminProductStatsResponse> getProductStats(@RequestBody AdminProductStatsRequest request) {
        log.info("管理端获取商品统计信息请求: {}", request);
        
        try {
            AdminProductStatsResponse stats = productApplicationService.getProductStatsForAdmin(request);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            log.error("管理端获取商品统计信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品统计信息失败: " + e.getMessage());
        }
    }
}
