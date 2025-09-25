package com.company.benefit.modules.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单创建请求
 */
@Data
public class OrderCreateRequest {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;
    
    @NotNull(message = "订单项不能为空")
    private List<OrderItemRequest> items;
    
    private String remark;
    
    /**
     * 订单项请求
     */
    @Data
    public static class OrderItemRequest {
        
        @NotNull(message = "商品ID不能为空")
        private Long productId;
        
        @NotNull(message = "商品数量不能为空")
        private Integer quantity;
        
        private String remark;
    }
}