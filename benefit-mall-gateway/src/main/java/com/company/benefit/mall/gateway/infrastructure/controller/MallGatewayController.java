package com.company.benefit.mall.gateway.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.mall.gateway.modules.category.infrastructure.controller.CategoryController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 商城网关统一控制器
 * 整合所有领域模块的接口
 */
@Slf4j
@RestController
@RequestMapping("/api/mall")
@RequiredArgsConstructor
public class MallGatewayController {
    
    private final CategoryController categoryController;
    
    /**
     * 网关健康检查
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        log.info("商城网关健康检查");
        
        Map<String, Object> health = new HashMap<>();
        health.put("service", "benefit-mall-gateway");
        health.put("status", "UP");
        health.put("timestamp", java.time.LocalDateTime.now());
        health.put("version", "1.0.0");
        health.put("modules", new String[]{"category", "product", "search", "cart", "payment", "order", "address", "user"});
        
        return ApiResponse.success(health);
    }
    
    /**
     * 获取网关信息
     */
    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> info() {
        log.info("获取网关信息");
        
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Benefit Mall Gateway");
        info.put("description", "商城网关服务 - 基于DDD领域驱动设计");
        info.put("version", "1.0.0");
        info.put("architecture", "DDD + Spring Boot + WebFlux");
        Map<String, String> modules = new java.util.HashMap<>();
        modules.put("category", "分类管理模块");
        modules.put("product", "商品管理模块");
        modules.put("search", "搜索服务模块");
        modules.put("cart", "购物车模块");
        modules.put("payment", "支付模块");
        modules.put("order", "订单模块");
        modules.put("address", "收货地址模块");
        modules.put("user", "用户信息模块");
        info.put("modules", modules);
        
        return ApiResponse.success(info);
    }
}
