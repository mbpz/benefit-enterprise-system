package com.company.benefit.controller;

import com.company.benefit.model.ProductCategory;
import com.company.benefit.service.ProductCategoryService;
import com.company.benefit.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private ProductCategoryService categoryService;

    /**
     * 获取分类列表
     */
    @PostMapping("/list")
    public ApiResponse<List<ProductCategory>> getCategoryList() {
        try {
            List<ProductCategory> categories = categoryService.getCategoryList();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            return ApiResponse.error("获取分类列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取分类树
     */
    @PostMapping("/tree")
    public ApiResponse<List<ProductCategory>> getCategoryTree() {
        try {
            List<ProductCategory> categoryTree = categoryService.getCategoryTree();
            return ApiResponse.success(categoryTree);
        } catch (Exception e) {
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }

    /**
     * 获取分类详情
     */
    @PostMapping("/detail")
    public ApiResponse<ProductCategory> getCategoryDetail(@RequestBody CategoryDetailRequest request) {
        try {
            ProductCategory category = categoryService.getCategoryById(request.getId());
            if (category != null) {
                return ApiResponse.success(category);
            } else {
                return ApiResponse.error("分类不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error("获取分类详情失败: " + e.getMessage());
        }
    }

    // 请求对象类
    public static class CategoryDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
