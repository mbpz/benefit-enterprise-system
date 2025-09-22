package com.company.benefit.service;

import java.math.BigDecimal;
import java.util.Map;

public interface WechatPayService {
    Map<String, String> createOrder(String orderNo, String amount, String description);
    
    boolean verifyNotify(Map<String, String> params);
    
    void handlePaySuccess(String orderNo);
    
    // 添加缺失的方法
    Map<String, String> createPayOrder(String orderNo, BigDecimal amount, String description);
    
    void handlePayNotify(String xmlData);
}
