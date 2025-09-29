package com.company.benefit.modules.category.application.service;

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
    Object createCategory(Object request);
    
    /**
     * 更新分类
     */
    Object updateCategory(Object request);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long categoryId);
}
