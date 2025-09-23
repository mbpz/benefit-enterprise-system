package com.company.benefit.mall.gateway.modules.category.infrastructure.controller;

import com.company.benefit.mall.gateway.common.ApiResponse;
import com.company.benefit.mall.gateway.modules.category.application.service.CategoryApplicationService;
import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/mall/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryApplicationService categoryApplicationService;
    
    /**
     * 获取所有分类
     */
    @PostMapping("/list")
    public ApiResponse<List<Category>> getAllCategories() {
        log.info("获取所有分类");
        try {
            List<Category> categories = categoryApplicationService.getAllCategories();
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
    public ApiResponse<List<Category>> getCategoryTree() {
        log.info("获取分类树");
        try {
            List<Category> categoryTree = categoryApplicationService.getCategoryTree();
            return ApiResponse.success(categoryTree);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取分类
     */
    @PostMapping("/detail")
    public ApiResponse<Category> getCategoryById(@RequestBody Long id) {
        log.info("获取分类详情: {}", id);
        try {
            Category category = categoryApplicationService.getCategoryById(id);
            if (category != null) {
                return ApiResponse.success(category);
            } else {
                return ApiResponse.error("分类不存在");
            }
        } catch (Exception e) {
            log.error("获取分类详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取子分类
     */
    @PostMapping("/children")
    public ApiResponse<List<Category>> getChildCategories(@RequestBody Long parentId) {
        log.info("获取子分类: {}", parentId);
        try {
            List<Category> children = categoryApplicationService.getChildCategories(parentId);
            return ApiResponse.success(children);
        } catch (Exception e) {
            log.error("获取子分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取子分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类路径
     */
    @PostMapping("/path")
    public ApiResponse<List<Category>> getCategoryPath(@RequestBody Long categoryId) {
        log.info("获取分类路径: {}", categoryId);
        try {
            List<Category> path = categoryApplicationService.getCategoryPath(categoryId);
            return ApiResponse.success(path);
        } catch (Exception e) {
            log.error("获取分类路径失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类路径失败: " + e.getMessage());
        }
    }
}
