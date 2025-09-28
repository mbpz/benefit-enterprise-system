package com.company.benefit.product.domain.service;

/**
 * 分类验证服务接口
 */
public interface CategoryValidationService {
    
    /**
     * 验证分类ID是否存在
     * @param categoryId 分类ID
     * @return 是否存在
     */
    boolean validateCategoryExists(Long categoryId);
    
    /**
     * 验证分类是否启用
     * @param categoryId 分类ID
     * @return 是否启用
     */
    boolean validateCategoryEnabled(Long categoryId);
}
