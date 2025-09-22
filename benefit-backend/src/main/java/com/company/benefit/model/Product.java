package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("products")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String description;
    
    private BigDecimal price;
    
    private String imageUrl;
    
    private Integer stock;
    
    private Long categoryId;
    
    private Integer status; // 0: 下架, 1: 上架
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    // 手动添加getter/setter方法以确保编译通过
    public String getProductName() { return name; }
    public void setProductName(String productName) { this.name = productName; }
}
