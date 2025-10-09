package com.company.benefit.modules.product.application.service.impl;

import com.company.benefit.modules.product.application.dto.ProductQueryRequest;
import com.company.benefit.modules.product.application.dto.ProductCreateRequest;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.infrastructure.client.ProductDubboClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 商品应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductApplicationServiceImpl implements ProductApplicationService {

    private final ProductDubboClient productDubboClient;

    @Override
    public Object queryProducts(ProductQueryRequest request) {
        log.info("查询商品列表: {}", request);

        try {
            // 转换为共享DTO
            com.company.benefit.shared.dto.ProductQueryRequest sharedRequest = new com.company.benefit.shared.dto.ProductQueryRequest();
            sharedRequest.setProductName(request.getProductName());
            sharedRequest.setProductCode(request.getProductCode());
            sharedRequest.setStatus(request.getStatus());
            sharedRequest.setCategoryId(request.getCategoryId());
            sharedRequest.setPageNum(request.getPageNum());
            sharedRequest.setPageSize(request.getPageSize());

            // 调用商品服务
            return productDubboClient.queryProducts(sharedRequest);
        } catch (Exception e) {
            log.error("查询商品列表失败: {}", e.getMessage(), e);
            // 返回空结果
            com.company.benefit.shared.dto.ProductQueryResponse response = new com.company.benefit.shared.dto.ProductQueryResponse();
            response.setProducts(java.util.Collections.emptyList());
            response.setTotal(0L);
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            return response;
        }
    }

    @Override
    public Object getProductById(Long productId) {
        log.info("获取商品详情: productId={}", productId);

        try {
            // 调用商品服务
            return productDubboClient.getProductById(productId);
        } catch (Exception e) {
            log.error("获取商品详情失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取商品详情失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object createProduct(ProductCreateRequest request) {
        log.info("创建商品: {}", request);

        try {
            // 转换为共享DTO
            com.company.benefit.shared.dto.ProductCreateRequest sharedRequest = new com.company.benefit.shared.dto.ProductCreateRequest();
            sharedRequest.setProductName(request.getProductName());
            sharedRequest.setProductCode(request.getProductCode());
            sharedRequest.setCategoryId(request.getCategoryId());
            sharedRequest.setPrice(request.getPrice());
            sharedRequest.setOriginalPrice(request.getOriginalPrice());
            sharedRequest.setStock(request.getStock());
            sharedRequest.setUnit(request.getUnit());
            sharedRequest.setStatus(request.getStatus());
            sharedRequest.setImageUrl(request.getImageUrl());
            sharedRequest.setDescription(request.getDescription());
            sharedRequest.setSpecification(request.getSpecification());

            // 调用商品服务
            return productDubboClient.createProduct(sharedRequest);
        } catch (Exception e) {
            log.error("创建商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建商品失败: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteProduct(Long productId) {
        log.info("删除商品: productId={}", productId);

        try {
            // 调用商品服务
            productDubboClient.deleteProduct(productId);
        } catch (Exception e) {
            log.error("删除商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除商品失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object getAvailableProducts(Long categoryId) {
        log.info("获取可用商品: categoryId={}", categoryId);

        try {
            // 调用商品服务
            return productDubboClient.getAvailableProducts(categoryId);
        } catch (Exception e) {
            log.error("获取可用商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取可用商品失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object searchProducts(String productCode) {
        log.info("搜索商品: productCode={}", productCode);

        try {
            // 调用商品服务
            return productDubboClient.searchProducts(productCode);
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("搜索商品失败: " + e.getMessage());
        }
    }
}
