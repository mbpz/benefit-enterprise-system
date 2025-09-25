package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 内部服务商品销量更新请求
 */
@Data
public class InternalProductSalesRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 销量数量
     */
    @NotNull(message = "销量数量不能为空")
    @Min(value = 1, message = "销量数量必须大于0")
    private Integer quantity;
}
