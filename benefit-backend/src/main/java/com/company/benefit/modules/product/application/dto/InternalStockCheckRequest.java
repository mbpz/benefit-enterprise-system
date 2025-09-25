package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 内部服务库存检查请求
 */
@Data
public class InternalStockCheckRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 检查数量
     */
    @NotNull(message = "检查数量不能为空")
    @Min(value = 1, message = "检查数量必须大于0")
    private Integer quantity;
}
