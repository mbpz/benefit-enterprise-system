package com.company.benefit.product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 */
@Data
@TableName("products")
public class Product {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 商品价格
     */
    private BigDecimal price;
    
    /**
     * 商品库存
     */
    private Integer stock;
    
    /**
     * 商品分类ID
     */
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
    
    /**
     * 销量
     */
    private Long salesCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
