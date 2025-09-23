package com.company.benefit.modules.product.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final ProductApplicationService productApplicationService;
    
    /**
     * 获取分类列表
     */
    @PostMapping("/list")
    public ApiResponse<List<ProductCategory>> getCategoryList() {
        log.info("获取分类列表请求");
        
        try {
            List<ProductCategory> categories = productApplicationService.getCategoryList();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    public ApiResponse<ProductCategory> createCategory(@Valid @RequestBody ProductCategory category) {
        log.info("创建分类请求: {}", category.getCategoryName());
        
        try {
            ProductCategory createdCategory = productApplicationService.createCategory(category);
            return ApiResponse.success(createdCategory);
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新分类
     */
    @PostMapping("/update")
    public ApiResponse<ProductCategory> updateCategory(@Valid @RequestBody ProductCategory category) {
        log.info("更新分类请求: id={}", category.getId());
        
        try {
            ProductCategory updatedCategory = productApplicationService.updateCategory(category);
            return ApiResponse.success(updatedCategory);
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
        log.info("删除分类请求: id={}", request.getId());
        
        try {
            productApplicationService.deleteCategory(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除分类失败: " + e.getMessage());
        }
    }
    
    // 请求对象类
    public static class CategoryDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
