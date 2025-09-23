package com.company.benefit.mall.gateway.modules.category.infrastructure.repository;

import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;

import java.util.List;

/**
 * 分类仓储接口
 */
public interface CategoryRepository {
    
    /**
     * 查找所有分类
     */
    List<Category> findAll();
    
    /**
     * 根据ID查找分类
     */
    Category findById(Long id);
    
    /**
     * 根据父ID查找子分类
     */
    List<Category> findByParentId(Long parentId);
    
    /**
     * 根据状态查找分类
     */
    List<Category> findByStatus(Integer status);
}
