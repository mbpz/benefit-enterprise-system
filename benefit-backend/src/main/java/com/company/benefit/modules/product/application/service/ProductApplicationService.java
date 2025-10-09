package com.company.benefit.modules.product.application.service;

import com.company.benefit.modules.product.application.dto.ProductQueryRequest;
import com.company.benefit.modules.product.application.dto.ProductCreateRequest;

/**
 * 商品应用服务接口
 */
public interface ProductApplicationService {

    /**
     * 查询商品列表
     */
    Object queryProducts(ProductQueryRequest request);

    /**
     * 根据ID获取商品详情
     */
    Object getProductById(Long productId);
    
    /**
     * 创建商品
     */
    Object createProduct(ProductCreateRequest request);
    
    /**
     * 删除商品
     */
    void deleteProduct(Long productId);
    
    /**
     * 获取可用商品（根据分类ID查询）
     */
    Object getAvailableProducts(Long categoryId);
    
    /**
     * 根据商品编码搜索商品
     */
    Object searchProducts(String productCode);
}
