package com.company.benefit.service.impl;

import com.company.benefit.service.WechatPayService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class WechatPayServiceImpl implements WechatPayService {
    
    @Override
    public Map<String, String> createOrder(String orderNo, String amount, String description) {
        // 简化实现，返回模拟的支付参数
        Map<String, String> result = new HashMap<>();
        result.put("prepayId", "prepay_" + orderNo);
        result.put("nonceStr", "nonce_" + System.currentTimeMillis());
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("package", "prepay_id=prepay_" + orderNo);
        result.put("signType", "MD5");
        result.put("paySign", "mock_sign_" + orderNo);
        return result;
    }
    
    @Override
    public boolean verifyNotify(Map<String, String> params) {
        // 简化实现，总是返回true
        return true;
    }
    
    @Override
    public void handlePaySuccess(String orderNo) {
        // 简化实现，只打印日志
        System.out.println("支付成功，订单号: " + orderNo);
    }
    
    @Override
    public Map<String, String> createPayOrder(String orderNo, BigDecimal amount, String description) {
        // 简化实现，返回模拟的支付参数
        Map<String, String> result = new HashMap<>();
        result.put("prepayId", "prepay_" + orderNo);
        result.put("nonceStr", "nonce_" + System.currentTimeMillis());
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("package", "prepay_id=prepay_" + orderNo);
        result.put("signType", "MD5");
        result.put("paySign", "mock_sign_" + orderNo);
        return result;
    }
    
    @Override
    public void handlePayNotify(String xmlData) {
        // 简化实现，只打印日志
        System.out.println("收到微信支付通知: " + xmlData);
    }
}
