package com.company.benefit.mall.gateway.modules.category.domain.service;

import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;

import java.util.List;

/**
 * 分类领域服务
 */
public interface CategoryDomainService {
    
    /**
     * 构建分类树
     */
    List<Category> buildCategoryTree(List<Category> categories);
    
    /**
     * 获取分类路径
     */
    List<Category> getCategoryPath(Long categoryId, List<Category> allCategories);
    
    /**
     * 验证分类层级
     */
    boolean validateCategoryLevel(Category category, List<Category> allCategories);
    
    /**
     * 获取子分类
     */
    List<Category> getChildCategories(Long parentId, List<Category> allCategories);
}
