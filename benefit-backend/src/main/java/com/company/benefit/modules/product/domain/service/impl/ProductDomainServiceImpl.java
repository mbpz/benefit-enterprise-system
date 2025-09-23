package com.company.benefit.modules.product.domain.service.impl;

import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import com.company.benefit.modules.product.domain.service.ProductDomainService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 商品领域服务实现
 */
@Service
public class ProductDomainServiceImpl implements ProductDomainService {
    
    @Override
    public boolean validateProduct(Product product) {
        if (product == null) {
            return false;
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(product.getProductName())) {
            return false;
        }
        
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (product.getStock() == null || product.getStock() < 0) {
            return false;
        }
        
        if (product.getCategoryId() == null) {
            return false;
        }
        
        // 验证价格逻辑
        if (product.getOriginalPrice() != null && 
            product.getOriginalPrice().compareTo(product.getPrice()) <= 0) {
            return false;
        }
        
        // 验证商品名称长度
        if (product.getProductName().length() > 100) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public boolean validateCategory(ProductCategory category) {
        if (category == null) {
            return false;
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(category.getCategoryName())) {
            return false;
        }
        
        // 验证分类名称长度
        if (category.getCategoryName().length() > 50) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public boolean canDeleteProduct(Product product) {
        if (product == null) {
            return false;
        }
        
        // 检查商品是否在订单中使用
        // 这里可以添加更复杂的业务逻辑
        // 比如检查是否有未完成的订单包含此商品
        
        return true;
    }
    
    @Override
    public boolean canPutOnSale(Product product) {
        if (product == null) {
            return false;
        }
        
        // 检查商品是否有库存
        if (product.getStock() == null || product.getStock() <= 0) {
            return false;
        }
        
        // 检查商品价格是否合理
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        return true;
    }
}
