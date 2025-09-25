package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城购物车更新请求
 */
@Data
public class MallCartUpdateRequest {
    
    @NotNull(message = "购物车项ID不能为空")
    private Long cartItemId;
    
    @NotNull(message = "商品数量不能为空")
    private Integer quantity;
    
    private String remark;
}