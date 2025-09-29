package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * 商品查询请求DTO
 */
@Data
public class ProductQueryRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 商品状态
     */
    private Integer status;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 页码
     */
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;
    
    /**
     * 页大小
     */
    @Min(value = 1, message = "页大小不能小于1")
    private Integer pageSize = 10;
}
