package com.company.benefit.modules.cart.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 商城购物车删除请求
 */
@Data
public class MallCartRemoveRequest {
    
    @NotNull(message = "购物车项ID列表不能为空")
    private List<Long> cartItemIds;
    
    private Long userId;
}