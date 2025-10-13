package com.company.benefit.mall.gateway.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.mall.gateway.infrastructure.client.CategoryDubboClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类API控制器 - 匹配前端调用路径
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryApiController {
    
    private final CategoryDubboClient categoryDubboClient;
    
    /**
     * 获取分类列表 - 匹配前端调用 /api/categories/list
     */
    @PostMapping("/list")
    public ApiResponse<List<Object>> getCategoryList() {
        log.info("获取分类列表");
        try {
            List<Object> categories = categoryDubboClient.getCategoryTree();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类树
     */
    @PostMapping("/tree")
    public ApiResponse<List<Object>> getCategoryTree() {
        log.info("获取分类树");
        try {
            List<Object> categoryTree = categoryDubboClient.getCategoryTree();
            return ApiResponse.success(categoryTree);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类下的可用商品
     */
    @PostMapping("/available-products")
    public ApiResponse<Object> getAvailableProducts(@RequestBody Long categoryId) {
        log.info("获取分类下的可用商品: categoryId={}", categoryId);
        try {
            Object products = categoryDubboClient.getAvailableProducts(categoryId);
            return ApiResponse.success(products);
        } catch (Exception e) {
            log.error("获取可用商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取可用商品失败: " + e.getMessage());
        }
    }
}
