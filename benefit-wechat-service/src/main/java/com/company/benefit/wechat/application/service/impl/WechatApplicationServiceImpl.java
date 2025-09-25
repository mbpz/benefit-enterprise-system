package com.company.benefit.wechat.application.service.impl;

import com.company.benefit.shared.util.JwtUtil;
import com.company.benefit.wechat.application.dto.WechatAuthRequest;
import com.company.benefit.wechat.application.dto.WechatAuthResponse;
import com.company.benefit.wechat.application.dto.WechatPayRequest;
import com.company.benefit.wechat.application.dto.WechatPayResponse;
import com.company.benefit.wechat.application.service.WechatApplicationService;
import com.company.benefit.wechat.domain.entity.WechatUser;
import com.company.benefit.wechat.domain.entity.WechatPayment;
import com.company.benefit.wechat.domain.repository.WechatUserRepository;
import com.company.benefit.wechat.domain.repository.WechatPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 微信应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatApplicationServiceImpl implements WechatApplicationService {
    
    private final WechatUserRepository wechatUserRepository;
    private final WechatPaymentRepository wechatPaymentRepository;
    private final JwtUtil jwtUtil;
    
    @Value("${wechat.app-id}")
    private String appId;
    
    @Value("${wechat.app-secret}")
    private String appSecret;
    
    @Override
    @Transactional
    public WechatAuthResponse wechatLogin(WechatAuthRequest request) {
        log.info("微信授权登录: code={}", request.getCode());
        
        // 1. 通过code获取access_token和openid
        String accessToken = getWechatAccessToken(request.getCode());
        String openId = getWechatOpenId(request.getCode());
        
        // 2. 获取微信用户信息
        WechatUser wechatUser = getWechatUserInfo(accessToken, openId);
        
        // 3. 检查用户是否已存在
        WechatUser existingUser = wechatUserRepository.findByOpenId(openId);
        boolean isNewUser = false;
        
        if (existingUser == null) {
            // 新用户，创建微信用户记录
            wechatUser.setOpenId(openId);
            wechatUser.setCreatedAt(LocalDateTime.now());
            wechatUser.setUpdatedAt(LocalDateTime.now());
            wechatUserRepository.insert(wechatUser);
            isNewUser = true;
        } else {
            // 更新用户信息
            wechatUser.setId(existingUser.getId());
            wechatUser.setUserId(existingUser.getUserId());
            wechatUser.setUpdatedAt(LocalDateTime.now());
            wechatUserRepository.updateById(wechatUser);
        }
        
        // 4. 生成JWT Token
        String token = jwtUtil.generateToken(wechatUser.getUserId(), wechatUser.getNickname(), "USER");
        
        // 5. 构建响应
        WechatAuthResponse response = new WechatAuthResponse();
        response.setUserId(wechatUser.getUserId());
        response.setOpenId(openId);
        response.setUnionId(wechatUser.getUnionId());
        response.setAccessToken(token);
        response.setExpiresIn(86400L);
        response.setIsNewUser(isNewUser);
        
        log.info("微信授权登录成功: userId={}, openId={}, isNewUser={}", 
                wechatUser.getUserId(), openId, isNewUser);
        return response;
    }
    
    @Override
    @Transactional
    public WechatPayResponse createWechatPay(WechatPayRequest request) {
        log.info("创建微信支付: orderId={}, amount={}", request.getOrderId(), request.getAmount());
        
        // 1. 创建微信支付记录
        WechatPayment payment = new WechatPayment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("pending");
        payment.setTradeType("JSAPI");
        payment.setOpenId(request.getOpenId());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        wechatPaymentRepository.insert(payment);
        
        // 2. 调用微信支付API创建预支付订单
        String prepayId = createWechatPrepayOrder(request);
        payment.setPrepayId(prepayId);
        wechatPaymentRepository.updateById(payment);
        
        // 3. 构建支付参数
        String payParams = buildWechatPayParams(prepayId);
        
        // 4. 构建响应
        WechatPayResponse response = new WechatPayResponse();
        response.setPrepayId(prepayId);
        response.setPayParams(payParams);
        response.setStatus("pending");
        
        log.info("创建微信支付成功: orderId={}, prepayId={}", request.getOrderId(), prepayId);
        return response;
    }
    
    @Override
    @Transactional
    public void handleWechatPayNotify(String notifyData) {
        log.info("处理微信支付回调");
        
        // 1. 验证签名
        if (!verifyWechatPayNotify(notifyData)) {
            throw new RuntimeException("微信支付回调签名验证失败");
        }
        
        // 2. 解析回调数据
        String orderId = parseWechatPayNotify(notifyData);
        
        // 3. 更新支付状态
        WechatPayment payment = wechatPaymentRepository.findByOrderId(Long.valueOf(orderId));
        if (payment != null) {
            payment.setStatus("success");
            payment.setPaidAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());
            wechatPaymentRepository.updateById(payment);
        }
        
        log.info("处理微信支付回调成功: orderId={}", orderId);
    }
    
    @Override
    public String queryWechatPayStatus(Long orderId) {
        log.info("查询微信支付状态: orderId={}", orderId);
        
        WechatPayment payment = wechatPaymentRepository.findByOrderId(orderId);
        if (payment == null) {
            throw new RuntimeException("支付记录不存在");
        }
        
        log.info("查询微信支付状态成功: orderId={}, status={}", orderId, payment.getStatus());
        return payment.getStatus();
    }
    
    @Override
    public Object getWechatUserInfo(String openId) {
        log.info("获取微信用户信息: openId={}", openId);
        
        WechatUser wechatUser = wechatUserRepository.findByOpenId(openId);
        if (wechatUser == null) {
            throw new RuntimeException("微信用户不存在");
        }
        
        log.info("获取微信用户信息成功: openId={}", openId);
        return wechatUser;
    }
    
    /**
     * 获取微信访问令牌
     */
    private String getWechatAccessToken(String code) {
        // 调用微信API获取access_token
        // 这里应该实现真实的微信API调用
        return "mock_access_token_" + code;
    }
    
    /**
     * 获取微信OpenID
     */
    private String getWechatOpenId(String code) {
        // 调用微信API获取openid
        // 这里应该实现真实的微信API调用
        return "mock_openid_" + code;
    }
    
    /**
     * 获取微信用户信息
     */
    private WechatUser getWechatUserInfo(String accessToken, String openId) {
        // 调用微信API获取用户信息
        // 这里应该实现真实的微信API调用
        WechatUser wechatUser = new WechatUser();
        wechatUser.setOpenId(openId);
        wechatUser.setNickname("微信用户");
        wechatUser.setAvatar("https://example.com/avatar.jpg");
        wechatUser.setGender(0);
        wechatUser.setCountry("中国");
        wechatUser.setProvince("广东");
        wechatUser.setCity("深圳");
        wechatUser.setLanguage("zh_CN");
        wechatUser.setSubscribe(1);
        wechatUser.setSubscribeTime(LocalDateTime.now());
        return wechatUser;
    }
    
    /**
     * 创建微信预支付订单
     */
    private String createWechatPrepayOrder(WechatPayRequest request) {
        // 调用微信支付API创建预支付订单
        // 这里应该实现真实的微信支付API调用
        return "mock_prepay_id_" + UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 构建微信支付参数
     */
    private String buildWechatPayParams(String prepayId) {
        // 构建微信支付参数
        // 这里应该实现真实的微信支付参数构建
        return "mock_pay_params_" + prepayId;
    }
    
    /**
     * 验证微信支付回调
     */
    private boolean verifyWechatPayNotify(String notifyData) {
        // 验证微信支付回调签名
        // 这里应该实现真实的签名验证
        return true;
    }
    
    /**
     * 解析微信支付回调
     */
    private String parseWechatPayNotify(String notifyData) {
        // 解析微信支付回调数据
        // 这里应该实现真实的数据解析
        return "mock_order_id";
    }
}
