package com.company.benefit.wechat.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.wechat.domain.entity.WechatPayment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 微信支付仓储接口
 */
@Mapper
public interface WechatPaymentRepository extends BaseMapper<WechatPayment> {
    
    /**
     * 根据订单ID查找微信支付记录
     */
    WechatPayment findByOrderId(Long orderId);
}
