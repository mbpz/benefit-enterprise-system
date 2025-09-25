package com.company.benefit.modules.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 商城端订单创建请求
 */
@Data
public class MallOrderCreateRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 收货地址ID
     */
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;
    
    /**
     * 购物车商品ID列表
     */
    @NotEmpty(message = "购物车商品不能为空")
    private List<Long> cartItemIds;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 支付方式: wechat, alipay, balance
     */
    private String paymentMethod = "wechat";
}
