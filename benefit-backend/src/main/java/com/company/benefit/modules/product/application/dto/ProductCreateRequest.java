package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 商品创建请求DTO
 */
@Data
public class ProductCreateRequest {
    
    @NotBlank(message = "商品名称不能为空")
    @Size(min = 1, max = 100, message = "商品名称长度在1-100个字符之间")
    private String productName;
    
    @Size(max = 500, message = "商品描述不能超过500个字符")
    private String description;
    
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @DecimalMax(value = "999999.99", message = "商品价格不能超过999999.99")
    private BigDecimal price;
    
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    @DecimalMax(value = "999999.99", message = "原价不能超过999999.99")
    private BigDecimal originalPrice;
    
    @Size(max = 200, message = "图片URL长度不能超过200个字符")
    private String imageUrl;
    
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    @Max(value = 999999, message = "库存数量不能超过999999")
    private Integer stock;
    
    @NotNull(message = "分类ID不能为空")
    @Positive(message = "分类ID必须为正数")
    private Long categoryId;
    
    @NotNull(message = "商品状态不能为空")
    @Min(value = 0, message = "商品状态值无效")
    @Max(value = 1, message = "商品状态值无效")
    private Integer status;
}
