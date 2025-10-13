package com.company.benefit.mall.gateway.infrastructure.client;

import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import com.company.benefit.shared.dubbo.ProductDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 商品服务Dubbo客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductDubboClient {
    
    @DubboReference
    private ProductDubboService productDubboService;
    
    /**
     * 获取商品列表
     */
    public ProductQueryResponse getProductList(ProductQueryRequest request) {
        log.info("调用商品服务获取商品列表: {}", request);
        return productDubboService.queryProducts(request);
    }
    
    /**
     * 根据ID获取商品
     */
    public Object getProductById(Long id) {
        log.info("调用商品服务获取商品详情: id={}", id);
        return productDubboService.getProductById(id);
    }
    
    /**
     * 获取可用商品（根据分类ID查询）
     */
    public Object getAvailableProducts(Long categoryId) {
        log.info("调用商品服务获取可用商品: categoryId={}", categoryId);
        return productDubboService.getAvailableProducts(categoryId);
    }
    
    /**
     * 根据商品编码搜索商品
     */
    public Object searchProducts(String productCode) {
        log.info("调用商品服务搜索商品: productCode={}", productCode);
        return productDubboService.searchProducts(productCode);
    }
}
