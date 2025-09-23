package com.company.benefit.modules.product.application.service;

import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import com.company.benefit.modules.product.infrastructure.controller.ProductController;

import java.util.List;

/**
 * 商品应用服务
 */
public interface ProductApplicationService {
    
    /**
     * 获取商品列表
     */
    List<Product> getProductList(ProductController.ProductQueryRequest request);
    
    /**
     * 根据ID获取商品
     */
    Product getProductById(Long id);
    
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
    void deleteProduct(Long id);
    
    /**
     * 上架商品
     */
    void putOnSale(Long id);
    
    /**
     * 下架商品
     */
    void takeOffSale(Long id);
    
    /**
     * 获取分类列表
     */
    List<ProductCategory> getCategoryList();
    
    /**
     * 创建分类
     */
    ProductCategory createCategory(ProductCategory category);
    
    /**
     * 更新分类
     */
    ProductCategory updateCategory(ProductCategory category);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
    
    /**
     * 减少库存
     */
    void reduceStock(Long productId, Integer quantity);
    
    /**
     * 增加库存
     */
    void increaseStock(Long productId, Integer quantity);
}
