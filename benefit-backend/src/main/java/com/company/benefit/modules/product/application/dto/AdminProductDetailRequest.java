package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端商品详情请求
 */
@Data
public class AdminProductDetailRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
}
