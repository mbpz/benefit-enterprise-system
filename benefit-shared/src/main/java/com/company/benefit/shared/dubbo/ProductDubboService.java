package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import com.company.benefit.shared.dto.ProductCreateRequest;

/**
 * 商品服务Dubbo接口
 */
public interface ProductDubboService {

    /**
     * 查询商品列表
     */
    ProductQueryResponse queryProducts(ProductQueryRequest request);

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