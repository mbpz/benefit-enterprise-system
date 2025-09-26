package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;

/**
 * 产品服务Dubbo接口
 */
public interface ProductDubboService {
    
    /**
     * 查询产品列表
     */
    ProductQueryResponse queryProducts(ProductQueryRequest request);
    
    /**
     * 根据ID获取产品详情
     */
    Object getProductById(Long productId);
}
