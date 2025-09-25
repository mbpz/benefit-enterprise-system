package com.company.benefit.modules.product.application.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * 商城端推荐商品请求
 */
@Data
public class MallRecommendRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 推荐数量
     */
    @NotNull(message = "推荐数量不能为空")
    @Min(value = 1, message = "推荐数量必须大于0")
    private Integer limit = 10;
    
    /**
     * 推荐类型: hot(热门), new(新品), similar(相似), personal(个性化)
     */
    private String recommendType = "hot";
    
    /**
     * 分类ID（可选，用于分类推荐）
     */
    private Long categoryId;
}
