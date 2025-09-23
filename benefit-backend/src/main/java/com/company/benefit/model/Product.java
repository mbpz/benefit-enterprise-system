package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("product_name")
    private String productName; // 商品名称
    
    private String description;
    
    private BigDecimal price;
    
    private BigDecimal originalPrice; // 原价
    
    @TableField("image_url")
    private String imageUrl;
    
    private Integer stock;
    
    @TableField("category_id")
    private Long categoryId;
    
    private Integer status; // 0: 下架, 1: 上架
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 手动添加getter/setter方法以确保编译通过
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getName() { return productName; } // 兼容性方法
    public void setName(String name) { this.productName = name; } // 兼容性方法
}
