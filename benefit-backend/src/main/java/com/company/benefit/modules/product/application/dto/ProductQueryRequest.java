package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;

/**
 * 商品查询请求DTO
 */
@Data
public class ProductQueryRequest {
    
    private String keyword;
    
    private Long categoryId;
    
    @Min(value = 0, message = "商品状态值无效")
    @Max(value = 1, message = "商品状态值无效")
    private Integer status;
    
    @Positive(message = "页码必须为正数")
    private Integer pageNum = 1;
    
    @Min(value = 1, message = "每页大小不能小于1")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer pageSize = 10;
}
