package com.company.benefit.product.application.service.impl;

import com.company.benefit.shared.dubbo.ProductDubboService;
import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * 商品服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP")
@RequiredArgsConstructor
public class ProductDubboServiceImpl implements ProductDubboService {
    
    @Override
    public ProductQueryResponse queryProducts(ProductQueryRequest request) {
        log.info("Dubbo调用查询产品列表: {}", request);
        
        // 创建响应对象
        ProductQueryResponse response = new ProductQueryResponse();
        response.setProducts(java.util.Collections.emptyList());
        response.setTotal(0L);
        response.setPageNum(request.getPageNum());
        response.setPageSize(request.getPageSize());
        
        return response;
    }
    
    @Override
    public Object getProductById(Long productId) {
        log.info("Dubbo调用获取产品详情: productId={}", productId);
        // TODO: 实现获取产品详情逻辑
        return null;
    }
}
