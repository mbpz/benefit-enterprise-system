package com.company.benefit.modules.category.application.service;

import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryCreateRequest;
import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryUpdateRequest;

/**
 * 分类应用服务接口
 */
public interface CategoryApplicationService {

    /**
     * 获取分类树
     */
    Object getCategoryTree();
    
    /**
     * 创建分类
     */
    Object createCategory(CategoryCreateRequest request);
    
    /**
     * 更新分类
     */
    Object updateCategory(CategoryUpdateRequest request);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long categoryId);
    
    /**
     * 获取分类下的可用商品
     */
    Object getAvailableProducts(Long categoryId);
}
