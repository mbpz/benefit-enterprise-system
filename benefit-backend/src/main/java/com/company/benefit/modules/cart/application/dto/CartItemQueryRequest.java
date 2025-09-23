package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 购物车项查询请求
 */
@Data
public class CartItemQueryRequest {
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
}
