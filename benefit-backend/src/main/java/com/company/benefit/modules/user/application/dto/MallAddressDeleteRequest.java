package com.company.benefit.modules.user.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商城端收货地址删除请求
 */
@Data
public class MallAddressDeleteRequest {
    
    /**
     * 地址ID
     */
    @NotNull(message = "地址ID不能为空")
    private Long addressId;
}
