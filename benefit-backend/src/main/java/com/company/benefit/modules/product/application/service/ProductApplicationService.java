package com.company.benefit.modules.product.application.service;

import com.company.benefit.modules.product.application.dto.ProductQueryRequest;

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
}
