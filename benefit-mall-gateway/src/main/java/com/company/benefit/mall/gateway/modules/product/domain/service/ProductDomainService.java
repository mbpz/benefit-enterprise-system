package com.company.benefit.mall.gateway.modules.product.domain.service;

import com.company.benefit.mall.gateway.modules.product.domain.entity.Product;

import java.util.List;

/**
 * 商品领域服务
 */
public interface ProductDomainService {
    
    /**
     * 验证商品信息
     */
    boolean validateProduct(Product product);
    
    /**
     * 计算商品评分
     */
    Double calculateProductScore(Product product);
    
    /**
     * 判断商品是否推荐
     */
    boolean isRecommended(Product product, Long userId);
    
    /**
     * 获取相关商品
     */
    List<Product> getRelatedProducts(Product product, List<Product> allProducts);
    
    /**
     * 排序商品列表
     */
    List<Product> sortProducts(List<Product> products, String sortBy);
}
