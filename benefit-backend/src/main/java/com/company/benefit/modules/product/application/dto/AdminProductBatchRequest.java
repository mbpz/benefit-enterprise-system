package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 管理端商品批量操作请求
 */
@Data
public class AdminProductBatchRequest {
    
    /**
     * 商品ID列表
     */
    @NotNull(message = "商品ID列表不能为空")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> productIds;
}
