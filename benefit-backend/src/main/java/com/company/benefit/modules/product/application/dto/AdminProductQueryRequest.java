package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 管理端商品查询请求
 */
@Data
public class AdminProductQueryRequest {
    
    /**
     * 关键词搜索
     */
    private String keyword;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 商品状态: 0-下架, 1-上架
     */
    private Integer status;
    
    /**
     * 价格范围 - 最低价格
     */
    private Double minPrice;
    
    /**
     * 价格范围 - 最高价格
     */
    private Double maxPrice;
    
    /**
     * 库存范围 - 最低库存
     */
    private Integer minStock;
    
    /**
     * 库存范围 - 最高库存
     */
    private Integer maxStock;
    
    /**
     * 创建时间范围 - 开始时间
     */
    private String startTime;
    
    /**
     * 创建时间范围 - 结束时间
     */
    private String endTime;
    
    /**
     * 排序方式: price_asc, price_desc, stock_asc, stock_desc, sales_asc, sales_desc, create_time_asc, create_time_desc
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
}
