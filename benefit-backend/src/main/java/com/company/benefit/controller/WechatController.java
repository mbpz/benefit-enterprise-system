package com.company.benefit.controller;

import com.company.benefit.service.WechatAuthService;
import com.company.benefit.service.WechatPayService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;

import java.math.BigDecimal;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 微信相关控制器
 */
@RestController
@RequestMapping("/api/wechat")
@RequiredArgsConstructor
public class WechatController {

    private final WxMpService wxMpService;
    private final WechatAuthService wechatAuthService;
    private final WechatPayService wechatPayService;

    /**
     * 微信服务器验证
     */
    @GetMapping("/callback")
    public String authGet(
            HttpServletRequest request,
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            @RequestParam("echostr") String echostr) {
        
        if (wxMpService.checkSignature(timestamp, nonce, signature)) {
            return echostr;
        }
        return "非法请求";
    }

    /**
     * 微信消息处理
     */
    @PostMapping("/callback")
    public String post(
            @RequestBody String requestBody,
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            @RequestParam("openid") String openid,
            @RequestParam("encrypt_type") String encType,
            @RequestParam("msg_signature") String msgSignature) {
        
        // 处理微信消息
        return "";
    }

    /**
     * 微信授权登录回调
     */
    @GetMapping("/auth/callback")
    public ApiResponse<String> authCallback(
            @RequestParam("code") String code,
            @RequestParam("state") String state) {
        
        String result = wechatAuthService.handleAuthCallback(code, state);
        return ApiResponse.success(result);
    }

    /**
     * 创建微信支付订单
     */
    @PostMapping("/pay/create")
    public ApiResponse<Map<String, String>> createPayOrder(
            @RequestBody PayOrderRequest request,
            @RequestHeader("Authorization") String token) {
        
        String openid = extractOpenidFromToken(token);
        Map<String, String> payParams = wechatPayService.createPayOrder(
            request.getOrderNo(), 
            request.getAmount(), 
            openid
        );
        return ApiResponse.success(payParams);
    }

    /**
     * 微信支付结果通知
     */
    @PostMapping("/pay/notify")
    public String payNotify(@RequestBody String xmlData) {
        try {
            // 处理支付结果通知
            wechatPayService.handlePayNotify(xmlData);
            
            // 返回成功响应给微信服务器
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } catch (Exception e) {
            // 记录错误日志
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[ERROR]]></return_msg></xml>";
        }
    }

    /**
     * 从token中提取openid
     */
    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}

/**
 * 支付订单请求对象
 */
class PayOrderRequest {
    private String orderNo;
    private BigDecimal amount;
    
    // getter and setter
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}