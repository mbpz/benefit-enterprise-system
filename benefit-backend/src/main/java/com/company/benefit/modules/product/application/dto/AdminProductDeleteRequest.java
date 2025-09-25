package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 管理端商品删除请求
 */
@Data
public class AdminProductDeleteRequest {
    
    /**
     * 商品ID列表
     */
    @NotNull(message = "商品ID列表不能为空")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> productIds;
}
