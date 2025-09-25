package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Min;
import javax.validation.constraints.DecimalMin;

/**
 * 管理端商品更新请求
 */
@Data
public class AdminProductUpdateRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    private String productName;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 商品价格
     */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.0", message = "商品价格必须大于等于0")
    private Double price;
    
    /**
     * 商品库存
     */
    @NotNull(message = "商品库存不能为空")
    @Min(value = 0, message = "商品库存必须大于等于0")
    private Integer stock;
    
    /**
     * 商品分类ID
     */
    @NotNull(message = "商品分类ID不能为空")
    private Long categoryId;
    
    /**
     * 商品图片
     */
    private String imageUrl;
    
    /**
     * 商品状态: 0-下架, 1-上架
     */
    private Integer status;
    
    /**
     * 商品排序
     */
    private Integer sortOrder;
    
    /**
     * 商品标签
     */
    private String tags;
    
    /**
     * 商品规格
     */
    private String specifications;
    
    /**
     * 商品重量（克）
     */
    private Integer weight;
    
    /**
     * 商品体积（立方厘米）
     */
    private Integer volume;
}
