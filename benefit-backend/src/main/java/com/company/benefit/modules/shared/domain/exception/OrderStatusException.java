package com.company.benefit.modules.shared.domain.exception;

import com.company.benefit.shared.exception.BusinessException;

/**
 * 订单状态异常
 */
public class OrderStatusException extends BusinessException {
    
    public OrderStatusException(String message) {
        super(400, message);
    }
    
    public OrderStatusException(String currentStatus, String requiredStatus) {
        super(400, String.format("订单状态错误，当前状态: %s，需要状态: %s", currentStatus, requiredStatus));
    }
}
