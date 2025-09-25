package com.company.benefit.modules.auth.infrastructure.client;

import com.company.benefit.product.application.dto.ProductQueryRequest;
import com.company.benefit.product.domain.entity.Product;
import com.company.benefit.shared.dubbo.ProductDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import java.util.List;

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
    public List<Product> getProductList(ProductQueryRequest request) {
        log.info("调用商品服务获取商品列表: {}", request);
        return productDubboService.getProductList(request);
    }
    
    /**
     * 根据ID获取商品
     */
    public Product getProductById(Long id) {
        log.info("调用商品服务获取商品详情: id={}", id);
        return productDubboService.getProductById(id);
    }
    
    /**
     * 检查商品库存
     */
    public boolean checkStock(Long productId, Integer quantity) {
        log.info("调用商品服务检查库存: productId={}, quantity={}", productId, quantity);
        return productDubboService.checkStock(productId, quantity);
    }
}
