package com.company.benefit.shared.dubbo;

import com.company.benefit.product.application.dto.ProductQueryRequest;
import com.company.benefit.product.domain.entity.Product;

import java.util.List;

/**
 * 商品服务Dubbo接口
 */
public interface ProductDubboService {
    
    /**
     * 获取商品列表
     */
    List<Product> getProductList(ProductQueryRequest request);
    
    /**
     * 根据ID获取商品
     */
    Product getProductById(Long id);
    
    /**
     * 检查商品库存
     */
    boolean checkStock(Long productId, Integer quantity);
}
