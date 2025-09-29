package com.company.benefit.modules.category.infrastructure.controller;

import com.company.benefit.modules.category.application.service.CategoryApplicationService;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 分类管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryApplicationService categoryApplicationService;
    
    /**
     * 获取分类树
     */
    @PostMapping("/tree")
    public ApiResponse<Object> getCategoryTree() {
        log.info("获取分类树请求");
        try {
            Object result = categoryApplicationService.getCategoryTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建分类
     */
    @PostMapping("/create")
    public ApiResponse<Object> createCategory(@RequestBody CategoryCreateRequest request) {
        log.info("创建分类请求: {}", request);
        try {
            Object result = categoryApplicationService.createCategory(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新分类
     */
    @PostMapping("/update")
    public ApiResponse<Object> updateCategory(@RequestBody CategoryUpdateRequest request) {
        log.info("更新分类请求: {}", request);
        try {
            Object result = categoryApplicationService.updateCategory(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("更新分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除分类
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteCategory(@RequestBody CategoryDeleteRequest request) {
        log.info("删除分类请求: categoryId={}", request.getId());
        try {
            categoryApplicationService.deleteCategory(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类下的可用商品
     */
    @PostMapping("/available-products")
    public ApiResponse<Object> getAvailableProducts(@RequestBody AvailableProductsRequest request) {
        log.info("获取分类可用商品请求: categoryId={}", request.getCategoryId());
        try {
            Object result = categoryApplicationService.getAvailableProducts(request.getCategoryId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类可用商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类可用商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 分类创建请求
     */
    public static class CategoryCreateRequest {
        private String categoryName;
        private Long parentId;
        private Integer sortOrder;
        
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }
    
    /**
     * 分类更新请求
     */
    public static class CategoryUpdateRequest {
        private Long id;
        private String categoryName;
        private Long parentId;
        private Integer sortOrder;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }
    
    /**
     * 分类删除请求
     */
    public static class CategoryDeleteRequest {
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
}
