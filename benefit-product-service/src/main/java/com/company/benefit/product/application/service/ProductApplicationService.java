package com.company.benefit.product.application.service;

import com.company.benefit.product.domain.entity.Product;

import java.util.List;

/**
 * 商品应用服务
 */
public interface ProductApplicationService {
    
    /**
     * 获取商品列表
     */
    List<Product> getProductList(Long categoryId, String keyword, Integer pageNum, Integer pageSize);
    
    /**
     * 根据ID获取商品
     */
    Product getProductById(Long productId);
    
    /**
     * 创建商品
     */
    Product createProduct(Product product);
    
    /**
     * 更新商品
     */
    Product updateProduct(Product product);
    
    /**
     * 删除商品
     */
    void deleteProduct(Long productId);
    
    /**
     * 检查库存
     */
    boolean checkStock(Long productId, Integer quantity);
    
    /**
     * 减少库存
     */
    void reduceStock(Long productId, Integer quantity);
    
    /**
     * 增加库存
     */
    void increaseStock(Long productId, Integer quantity);
}
