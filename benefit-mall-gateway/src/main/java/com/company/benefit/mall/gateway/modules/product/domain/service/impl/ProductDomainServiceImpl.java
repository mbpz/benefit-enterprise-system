package com.company.benefit.mall.gateway.modules.product.domain.service.impl;

import com.company.benefit.mall.gateway.modules.product.domain.entity.Product;
import com.company.benefit.mall.gateway.modules.product.domain.service.ProductDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品领域服务实现
 */
@Slf4j
@Service
public class ProductDomainServiceImpl implements ProductDomainService {
    
    @Override
    public boolean validateProduct(Product product) {
        if (product == null) {
            return false;
        }
        
        // 验证基本信息
        if (product.getProductName() == null || product.getProductName().trim().isEmpty()) {
            return false;
        }
        
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (product.getStock() == null || product.getStock() < 0) {
            return false;
        }
        
        if (product.getStatus() == null || (product.getStatus() != 0 && product.getStatus() != 1)) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public Double calculateProductScore(Product product) {
        if (product == null) {
            return 0.0;
        }
        
        double score = 0.0;
        
        // 销量评分 (0-40分)
        if (product.getSales() != null) {
            score += Math.min(product.getSales() / 10.0, 40.0);
        }
        
        // 库存评分 (0-20分)
        if (product.getStock() != null && product.getStock() > 0) {
            score += 20.0;
        }
        
        // 价格评分 (0-20分)
        if (product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            score += 20.0;
        }
        
        // 状态评分 (0-20分)
        if (product.isOnSale()) {
            score += 20.0;
        }
        
        return Math.min(score, 100.0);
    }
    
    @Override
    public boolean isRecommended(Product product, Long userId) {
        if (product == null || !product.isOnSale()) {
            return false;
        }
        
        // 基于商品评分推荐
        Double score = calculateProductScore(product);
        return score >= 60.0;
    }
    
    @Override
    public List<Product> getRelatedProducts(Product product, List<Product> allProducts) {
        if (product == null || allProducts == null || allProducts.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        return allProducts.stream()
            .filter(p -> !p.getId().equals(product.getId()))
            .filter(p -> p.getCategoryId() != null && p.getCategoryId().equals(product.getCategoryId()))
            .filter(Product::isOnSale)
            .sorted((p1, p2) -> {
                Double score1 = calculateProductScore(p1);
                Double score2 = calculateProductScore(p2);
                return score2.compareTo(score1);
            })
            .limit(5)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Product> sortProducts(List<Product> products, String sortBy) {
        if (products == null || products.isEmpty()) {
            return products;
        }
        
        switch (sortBy.toLowerCase()) {
            case "price_asc":
                return products.stream()
                    .sorted(Comparator.comparing(Product::getPrice))
                    .collect(Collectors.toList());
            case "price_desc":
                return products.stream()
                    .sorted(Comparator.comparing(Product::getPrice).reversed())
                    .collect(Collectors.toList());
            case "sales_desc":
                return products.stream()
                    .sorted(Comparator.comparing(Product::getSales, Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());
            case "created_desc":
                return products.stream()
                    .sorted(Comparator.comparing(Product::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());
            default:
                return products;
        }
    }
}
