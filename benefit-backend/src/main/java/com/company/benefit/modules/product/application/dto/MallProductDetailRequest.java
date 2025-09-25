package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端商品详情请求
 */
@Data
public class MallProductDetailRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 用户ID（用于个性化推荐）
     */
    private Long userId;
}
