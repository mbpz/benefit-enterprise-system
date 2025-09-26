package com.company.benefit.modules.product.infrastructure.client;

import com.company.benefit.shared.dubbo.ProductDubboService;
import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 商品服务Dubbo客户端
 */
@Slf4j
@Component
public class ProductDubboClient {

    @DubboReference
    private ProductDubboService productDubboService;

    /**
     * 调用商品查询服务
     */
    public ProductQueryResponse queryProducts(ProductQueryRequest request) {
        log.info("调用商品服务查询商品列表: {}", request);
        return productDubboService.queryProducts(request);
    }

    /**
     * 调用商品详情服务
     */
    public Object getProductById(Long productId) {
        log.info("调用商品服务获取商品详情: productId={}", productId);
        return productDubboService.getProductById(productId);
    }
}
