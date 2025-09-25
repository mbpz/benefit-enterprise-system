package com.company.benefit.modules.shared.domain.exception;

import com.company.benefit.shared.exception.BusinessException;

/**
 * 库存不足异常
 */
public class InsufficientStockException extends BusinessException {
    
    public InsufficientStockException(String message) {
        super(400, message);
    }
    
    public InsufficientStockException(String productName, int requested, int available) {
        super(400, String.format("商品 %s 库存不足，请求数量: %d，可用库存: %d", productName, requested, available));
    }
}
