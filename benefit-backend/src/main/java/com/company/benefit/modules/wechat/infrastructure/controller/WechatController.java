package com.company.benefit.modules.wechat.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.modules.wechat.application.dto.WechatPayRequest;
import com.company.benefit.modules.wechat.application.service.WechatApplicationService;
import com.company.benefit.modules.wechat.domain.entity.WechatUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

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
     * 获取微信授权URL
     */
    @PostMapping("/auth/url")
    public ApiResponse<String> getAuthUrl(@RequestBody AuthUrlRequest request) {
        try {
            String authUrl = wechatApplicationService.getAuthUrl(request.getRedirectUri());
            return ApiResponse.success(authUrl);
        } catch (Exception e) {
            log.error("获取微信授权URL失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取微信授权URL失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理微信授权回调
     */
    @PostMapping("/auth/callback")
    public ApiResponse<WechatUser> handleAuthCallback(@Valid @RequestBody WechatAuthRequest request) {
        try {
            WechatUser wechatUser = wechatApplicationService.handleAuthCallback(request);
            return ApiResponse.success(wechatUser);
        } catch (Exception e) {
            log.error("处理微信授权回调失败: {}", e.getMessage(), e);
            return ApiResponse.error("处理微信授权回调失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取JSAPI签名
     */
    @PostMapping("/jsapi/signature")
    public ApiResponse<Map<String, String>> getJsapiSignature(@RequestBody JsapiSignatureRequest request) {
        try {
            Map<String, String> signature = wechatApplicationService.getJsapiSignature(request.getUrl());
            return ApiResponse.success(signature);
        } catch (Exception e) {
            log.error("获取JSAPI签名失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取JSAPI签名失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建微信支付订单
     */
    @PostMapping("/pay/create")
    public ApiResponse<Map<String, String>> createPayOrder(@Valid @RequestBody WechatPayRequest request) {
        try {
            Map<String, String> payParams = wechatApplicationService.createPayOrder(request);
            return ApiResponse.success(payParams);
        } catch (Exception e) {
            log.error("创建微信支付订单失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建微信支付订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理微信支付结果通知
     */
    @PostMapping("/pay/notify")
    public String handlePayNotify(@RequestBody String xmlData) {
        try {
            wechatApplicationService.handlePayNotify(xmlData);
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } catch (Exception e) {
            log.error("处理微信支付结果通知失败: {}", e.getMessage(), e);
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[ERROR]]></return_msg></xml>";
        }
    }
    
    /**
     * 授权URL请求
     */
    public static class AuthUrlRequest {
        private String redirectUri;
        
        public String getRedirectUri() { return redirectUri; }
        public void setRedirectUri(String redirectUri) { this.redirectUri = redirectUri; }
    }
    
    /**
     * JSAPI签名请求
     */
    public static class JsapiSignatureRequest {
        private String url;
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }
}
