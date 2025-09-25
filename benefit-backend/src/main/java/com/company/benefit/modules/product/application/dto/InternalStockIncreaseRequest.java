package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 内部服务库存增加请求
 */
@Data
public class InternalStockIncreaseRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 增加数量
     */
    @NotNull(message = "增加数量不能为空")
    @Min(value = 1, message = "增加数量必须大于0")
    private Integer quantity;
}
