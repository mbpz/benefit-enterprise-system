package com.company.benefit.modules.shared.domain.exception;

import com.company.benefit.shared.exception.BusinessException;

/**
 * 商品不存在异常
 */
public class ProductNotFoundException extends BusinessException {
    
    public ProductNotFoundException(String message) {
        super(404, message);
    }
    
    public ProductNotFoundException(Long productId) {
        super(404, "商品不存在: " + productId);
    }
}
