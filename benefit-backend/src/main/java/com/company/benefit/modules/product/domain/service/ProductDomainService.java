package com.company.benefit.modules.product.domain.service;

import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;

/**
 * 商品领域服务
 */
public interface ProductDomainService {
    
    /**
     * 验证商品信息
     */
    boolean validateProduct(Product product);
    
    /**
     * 验证分类信息
     */
    boolean validateCategory(ProductCategory category);
    
    /**
     * 检查商品是否可以删除
     */
    boolean canDeleteProduct(Product product);
    
    /**
     * 检查商品是否可以上架
     */
    boolean canPutOnSale(Product product);
}
