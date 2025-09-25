package com.company.benefit.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 订单创建请求
 */
@Data
public class OrderCreateRequest {
    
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
     * 订单商品列表
     */
    @NotEmpty(message = "订单商品不能为空")
    private List<OrderItemRequest> items;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 支付方式: wechat, alipay, balance
     */
    private String paymentMethod = "wechat";
    
    /**
     * 订单商品请求
     */
    @Data
    public static class OrderItemRequest {
        
        /**
         * 商品ID
         */
        @NotNull(message = "商品ID不能为空")
        private Long productId;
        
        /**
         * 商品数量
         */
        @NotNull(message = "商品数量不能为空")
        private Integer quantity;
    }
}
