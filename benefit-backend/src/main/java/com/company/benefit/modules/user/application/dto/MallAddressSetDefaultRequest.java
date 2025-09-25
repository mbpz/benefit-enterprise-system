package com.company.benefit.modules.user.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端设置默认收货地址请求
 */
@Data
public class MallAddressSetDefaultRequest {
    
    /**
     * 地址ID
     */
    @NotNull(message = "地址ID不能为空")
    private Long addressId;
}
