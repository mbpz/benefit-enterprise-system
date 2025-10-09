package com.company.benefit.modules.product.infrastructure.client;

import com.company.benefit.shared.dubbo.ProductDubboService;
import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import com.company.benefit.shared.dto.ProductCreateRequest;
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
    
    /**
     * 调用商品创建服务
     */
    public Object createProduct(ProductCreateRequest request) {
        log.info("调用商品服务创建商品: {}", request);
        return productDubboService.createProduct(request);
    }
    
    /**
     * 调用商品删除服务
     */
    public void deleteProduct(Long productId) {
        log.info("调用商品服务删除商品: productId={}", productId);
        productDubboService.deleteProduct(productId);
    }
    
    /**
     * 调用获取可用商品服务
     */
    public Object getAvailableProducts(Long categoryId) {
        log.info("调用商品服务获取可用商品: categoryId={}", categoryId);
        return productDubboService.getAvailableProducts(categoryId);
    }
    
    /**
     * 调用搜索商品服务
     */
    public Object searchProducts(String productCode) {
        log.info("调用商品服务搜索商品: productCode={}", productCode);
        return productDubboService.searchProducts(productCode);
    }
}
