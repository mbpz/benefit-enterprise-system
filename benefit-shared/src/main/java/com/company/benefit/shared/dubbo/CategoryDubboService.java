package com.company.benefit.shared.dubbo;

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
