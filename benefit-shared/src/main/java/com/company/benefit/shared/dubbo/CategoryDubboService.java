package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.CategoryCreateRequest;
import com.company.benefit.shared.dto.CategoryUpdateRequest;

import java.util.List;

/**
 * 分类服务Dubbo接口
 */
public interface CategoryDubboService {

    /**
     * 获取分类树
     */
    List<Object> getCategoryTree();
    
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
