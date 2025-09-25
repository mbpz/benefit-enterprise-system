package com.company.benefit.modules.user.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端收货地址查询请求
 */
@Data
public class MallAddressQueryRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
