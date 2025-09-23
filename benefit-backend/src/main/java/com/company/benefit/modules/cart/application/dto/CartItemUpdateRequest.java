package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 购物车项更新请求
 */
@Data
public class CartItemUpdateRequest {
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @NotNull(message = "数量不能为空")
    @Positive(message = "数量必须大于0")
    private Integer quantity;
}
