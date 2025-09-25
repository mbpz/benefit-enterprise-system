package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Min;
import java.util.List;

/**
 * 管理端商品库存调整请求
 */
@Data
public class AdminProductStockRequest {
    
    /**
     * 商品ID列表
     */
    @NotNull(message = "商品ID列表不能为空")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> productIds;
    
    /**
     * 操作类型: increase-增加, decrease-减少, set-设置
     */
    @NotNull(message = "操作类型不能为空")
    private String operation;
    
    /**
     * 调整数量
     */
    @NotNull(message = "调整数量不能为空")
    @Min(value = 0, message = "调整数量必须大于等于0")
    private Integer quantity;
}
