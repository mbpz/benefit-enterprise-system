package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 商城端购物车更新请求
 */
@Data
public class MallCartUpdateRequest {
    
    /**
     * 购物车商品ID
     */
    @NotNull(message = "购物车商品ID不能为空")
    private Long cartItemId;
    
    /**
     * 商品数量
     */
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    private Integer quantity;
}
