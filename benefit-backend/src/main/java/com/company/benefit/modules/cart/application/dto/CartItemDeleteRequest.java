package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 购物车项删除请求
 */
@Data
public class CartItemDeleteRequest {
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
}
