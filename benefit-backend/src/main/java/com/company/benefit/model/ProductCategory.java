package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品分类实体
 */
@Data
@TableName("product_category")
public class ProductCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String categoryName;
    private Long parentId; // 父分类ID，0表示一级分类
    private Integer sortOrder; // 排序序号
    private Integer status; // 0-禁用，1-启用
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 子分类列表（非数据库字段）
    @TableField(exist = false)
    private List<ProductCategory> children;
    
    // 手动添加getter/setter方法以确保编译通过
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public List<ProductCategory> getChildren() { return children; }
    public void setChildren(List<ProductCategory> children) { this.children = children; }
}