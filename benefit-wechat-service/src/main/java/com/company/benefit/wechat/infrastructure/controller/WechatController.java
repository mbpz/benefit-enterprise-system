package com.company.benefit.wechat.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import com.company.benefit.wechat.application.service.WechatApplicationService;
import com.company.benefit.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.wechat.application.dto.WechatAuthResponse;
import com.company.benefit.wechat.application.dto.WechatPayRequest;
import com.company.benefit.wechat.application.dto.WechatPayResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 微信控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/wechat")
@RequiredArgsConstructor
public class WechatController {
    
    private final WechatApplicationService wechatApplicationService;
    
    /**
     * 微信授权登录
     */
    @PostMapping("/auth/login")
    public ApiResponse<WechatAuthResponse> wechatLogin(@Valid @RequestBody WechatAuthRequest request) {
        log.info("微信授权登录请求: code={}", request.getCode());
        
        WechatAuthResponse response = wechatApplicationService.wechatLogin(request);
        return ApiResponse.success(response);
    }
    
    /**
     * 创建微信支付
     */
    @PostMapping("/pay/create")
    public ApiResponse<WechatPayResponse> createWechatPay(@Valid @RequestBody WechatPayRequest request) {
        log.info("创建微信支付请求: orderId={}, amount={}", request.getOrderId(), request.getAmount());
        
        WechatPayResponse response = wechatApplicationService.createWechatPay(request);
        return ApiResponse.success(response);
    }
    
    /**
     * 微信支付回调
     */
    @PostMapping("/pay/notify")
    public String wechatPayNotify(@RequestBody String notifyData) {
        log.info("微信支付回调请求");
        
        try {
            wechatApplicationService.handleWechatPayNotify(notifyData);
            return "SUCCESS";
        } catch (Exception e) {
            log.error("微信支付回调处理失败: {}", e.getMessage(), e);
            return "FAIL";
        }
    }
    
    /**
     * 查询微信支付状态
     */
    @GetMapping("/pay/query/{orderId}")
    public ApiResponse<String> queryWechatPayStatus(@PathVariable Long orderId) {
        log.info("查询微信支付状态请求: orderId={}", orderId);
        
        String status = wechatApplicationService.queryWechatPayStatus(orderId);
        return ApiResponse.success(status);
    }
}
