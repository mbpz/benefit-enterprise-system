package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 商城端商品查询请求
 */
@Data
public class MallProductQueryRequest {
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 关键词搜索
     */
    private String keyword;
    
    /**
     * 价格范围 - 最低价格
     */
    private Double minPrice;
    
    /**
     * 价格范围 - 最高价格
     */
    private Double maxPrice;
    
    /**
     * 排序方式: price_asc, price_desc, sales_desc, create_time_desc
     */
    private String sortBy = "create_time_desc";
    
    /**
     * 页码
     */
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 20;
    
    /**
     * 是否只显示有库存的商品
     */
    private Boolean inStockOnly = true;
    
    /**
     * 是否只显示上架的商品
     */
    private Boolean onSaleOnly = true;
}
