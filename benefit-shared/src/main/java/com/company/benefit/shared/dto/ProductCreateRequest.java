package com.company.benefit.shared.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品创建请求DTO
 */
@Data
public class ProductCreateRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称长度不能超过100个字符")
    private String productName;
    
    /**
     * 商品编码
     */
    @NotBlank(message = "商品编码不能为空")
    @Size(max = 50, message = "商品编码长度不能超过50个字符")
    private String productCode;
    
    /**
     * 商品分类ID
     */
    @NotNull(message = "商品分类不能为空")
    @Positive(message = "商品分类ID必须是正数")
    private Long categoryId;
    
    /**
     * 商品价格
     */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    private BigDecimal price;
    
    /**
     * 原价
     */
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    private BigDecimal originalPrice;
    
    /**
     * 库存数量
     */
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    private Integer stock;
    
    /**
     * 计量单位
     */
    @NotBlank(message = "计量单位不能为空")
    @Size(max = 20, message = "计量单位长度不能超过20个字符")
    private String unit;
    
    /**
     * 商品状态: 0-下架, 1-上架
     */
    @NotNull(message = "商品状态不能为空")
    @Min(value = 0, message = "商品状态值无效")
    @Max(value = 1, message = "商品状态值无效")
    private Integer status;
    
    /**
     * 商品图片URL
     */
    @Size(max = 500, message = "商品图片URL长度不能超过500个字符")
    private String imageUrl;
    
    /**
     * 商品描述
     */
    @Size(max = 2000, message = "商品描述长度不能超过2000个字符")
    private String description;
    
    /**
     * 规格参数
     */
    @Size(max = 1000, message = "规格参数长度不能超过1000个字符")
    private String specification;
}
