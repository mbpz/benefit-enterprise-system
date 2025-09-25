package com.company.benefit.modules.product.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.application.dto.*;
import com.company.benefit.modules.product.domain.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 内部服务商品控制器
 * 专门为服务间调用提供商品相关接口
 */
@Slf4j
@RestController
@RequestMapping("/api/internal/products")
@RequiredArgsConstructor
public class InternalProductController {
    
    private final ProductApplicationService productApplicationService;
    
    /**
     * 检查商品是否存在 - 内部服务专用
     * 用于订单服务验证商品是否存在
     */
    @PostMapping("/exists")
    public ApiResponse<Boolean> checkProductExists(@RequestBody InternalProductExistsRequest request) {
        log.info("内部服务检查商品是否存在: productId={}", request.getProductId());
        
        try {
            boolean exists = productApplicationService.checkProductExists(request.getProductId());
            return ApiResponse.success(exists);
        } catch (Exception e) {
            log.error("内部服务检查商品是否存在失败: {}", e.getMessage(), e);
            return ApiResponse.error("检查商品是否存在失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查库存 - 内部服务专用
     * 用于订单服务检查库存是否充足
     */
    @PostMapping("/stock/check")
    public ApiResponse<Boolean> checkStock(@Valid @RequestBody InternalStockCheckRequest request) {
        log.info("内部服务检查库存: productId={}, quantity={}", request.getProductId(), request.getQuantity());
        
        try {
            boolean hasStock = productApplicationService.checkStockForInternal(request.getProductId(), request.getQuantity());
            return ApiResponse.success(hasStock);
        } catch (Exception e) {
            log.error("内部服务检查库存失败: {}", e.getMessage(), e);
            return ApiResponse.error("检查库存失败: " + e.getMessage());
        }
    }
    
    /**
     * 减少库存 - 内部服务专用
     * 用于订单服务减少库存
     */
    @PostMapping("/stock/reduce")
    public ApiResponse<Void> reduceStock(@Valid @RequestBody InternalStockReduceRequest request) {
        log.info("内部服务减少库存: productId={}, quantity={}", request.getProductId(), request.getQuantity());
        
        try {
            productApplicationService.reduceStockForInternal(request.getProductId(), request.getQuantity());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("内部服务减少库存失败: {}", e.getMessage(), e);
            return ApiResponse.error("减少库存失败: " + e.getMessage());
        }
    }
    
    /**
     * 增加库存 - 内部服务专用
     * 用于订单取消时恢复库存
     */
    @PostMapping("/stock/increase")
    public ApiResponse<Void> increaseStock(@Valid @RequestBody InternalStockIncreaseRequest request) {
        log.info("内部服务增加库存: productId={}, quantity={}", request.getProductId(), request.getQuantity());
        
        try {
            productApplicationService.increaseStockForInternal(request.getProductId(), request.getQuantity());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("内部服务增加库存失败: {}", e.getMessage(), e);
            return ApiResponse.error("增加库存失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品基本信息 - 内部服务专用
     * 用于订单服务获取商品基本信息
     */
    @PostMapping("/info")
    public ApiResponse<InternalProductInfoResponse> getProductInfo(@RequestBody InternalProductInfoRequest request) {
        log.info("内部服务获取商品信息: productId={}", request.getProductId());
        
        try {
            InternalProductInfoResponse productInfo = productApplicationService.getProductInfoForInternal(request.getProductId());
            return ApiResponse.success(productInfo);
        } catch (Exception e) {
            log.error("内部服务获取商品信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量获取商品信息 - 内部服务专用
     * 用于订单服务批量获取商品信息
     */
    @PostMapping("/batch-info")
    public ApiResponse<List<InternalProductInfoResponse>> getBatchProductInfo(@RequestBody InternalBatchProductInfoRequest request) {
        log.info("内部服务批量获取商品信息: productIds={}", request.getProductIds());
        
        try {
            List<InternalProductInfoResponse> productInfos = productApplicationService.getBatchProductInfoForInternal(request.getProductIds());
            return ApiResponse.success(productInfos);
        } catch (Exception e) {
            log.error("内部服务批量获取商品信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("批量获取商品信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新商品销量 - 内部服务专用
     * 用于订单完成后更新商品销量
     */
    @PostMapping("/sales/update")
    public ApiResponse<Void> updateProductSales(@Valid @RequestBody InternalProductSalesRequest request) {
        log.info("内部服务更新商品销量: productId={}, quantity={}", request.getProductId(), request.getQuantity());
        
        try {
            productApplicationService.updateProductSalesForInternal(request.getProductId(), request.getQuantity());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("内部服务更新商品销量失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新商品销量失败: " + e.getMessage());
        }
    }
}
