package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;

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
}