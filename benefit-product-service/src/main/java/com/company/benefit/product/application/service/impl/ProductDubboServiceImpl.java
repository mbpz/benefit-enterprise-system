package com.company.benefit.product.application.service.impl;

import com.company.benefit.product.application.dto.ProductQueryRequest;
import com.company.benefit.product.application.service.ProductApplicationService;
import com.company.benefit.product.domain.entity.Product;
import com.company.benefit.shared.dubbo.ProductDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务Dubbo实现
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class ProductDubboServiceImpl implements ProductDubboService {
    
    private final ProductApplicationService productApplicationService;
    
    @Override
    public List<Product> getProductList(ProductQueryRequest request) {
        log.info("Dubbo调用获取商品列表: {}", request);
        return productApplicationService.getProductList(request);
    }
    
    @Override
    public Product getProductById(Long id) {
        log.info("Dubbo调用获取商品详情: id={}", id);
        return productApplicationService.getProductById(id);
    }
    
    @Override
    public boolean checkStock(Long productId, Integer quantity) {
        log.info("Dubbo调用检查商品库存: productId={}, quantity={}", productId, quantity);
        // TODO: 实现库存检查逻辑
        return true;
    }
}
