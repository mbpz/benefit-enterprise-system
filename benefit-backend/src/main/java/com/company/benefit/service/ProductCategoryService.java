package com.company.benefit.service;

import com.company.benefit.model.ProductCategory;
import java.util.List;

/**
 * 商品分类服务接口
 */
public interface ProductCategoryService {
    
    /**
     * 创建分类
     */
    ProductCategory createCategory(ProductCategory category);
    
    /**
     * 更新分类
     */
    ProductCategory updateCategory(Long id, ProductCategory category);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
    
    /**
     * 获取分类详情
     */
    ProductCategory getCategoryById(Long id);
    
    /**
     * 获取分类列表
     */
    List<ProductCategory> getCategoryList();
    
    /**
     * 获取分类树结构
     */
    List<ProductCategory> getCategoryTree();
    
    /**
     * 获取子分类
     */
    List<ProductCategory> getChildCategories(Long parentId);
}