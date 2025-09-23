package com.company.benefit.modules.order.application.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.util.List;

/**
 * 订单创建请求DTO
 */
@Data
public class OrderCreateRequest {
    
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须为正数")
    private Long userId;
    
    @NotEmpty(message = "订单商品不能为空")
    @Valid
    private List<OrderItemRequest> items;
    
    @Size(max = 200, message = "订单备注不能超过200个字符")
    private String remark;
    
    @Data
    public static class OrderItemRequest {
        
        @NotNull(message = "商品ID不能为空")
        @Positive(message = "商品ID必须为正数")
        private Long productId;
        
        @NotNull(message = "商品数量不能为空")
        @Min(value = 1, message = "商品数量必须大于0")
        @Max(value = 999, message = "商品数量不能超过999")
        private Integer quantity;
    }
}
