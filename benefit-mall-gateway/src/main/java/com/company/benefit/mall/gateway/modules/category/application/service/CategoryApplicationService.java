package com.company.benefit.mall.gateway.modules.category.application.service;

import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;

import java.util.List;

/**
 * 分类应用服务
 */
public interface CategoryApplicationService {
    
    /**
     * 获取所有分类
     */
    List<Category> getAllCategories();
    
    /**
     * 获取分类树
     */
    List<Category> getCategoryTree();
    
    /**
     * 根据ID获取分类
     */
    Category getCategoryById(Long id);
    
    /**
     * 获取子分类
     */
    List<Category> getChildCategories(Long parentId);
    
    /**
     * 获取分类路径
     */
    List<Category> getCategoryPath(Long categoryId);
}
