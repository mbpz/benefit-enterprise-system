package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端购物车删除请求
 */
@Data
public class MallCartRemoveRequest {
    
    /**
     * 购物车商品ID
     */
    @NotNull(message = "购物车商品ID不能为空")
    private Long cartItemId;
}
