package com.company.benefit.modules.product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品分类实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product_category")
public class ProductCategory {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String categoryName;
    
    private Long parentId;
    
    private Integer sortOrder;
    
    private Integer status;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 子分类列表（非数据库字段）
    @TableField(exist = false)
    private List<ProductCategory> children;
    
    /**
     * 检查是否为根分类
     */
    public boolean isRoot() {
        return parentId == null || parentId == 0;
    }
    
    /**
     * 检查是否激活
     */
    public boolean isActive() {
        return status != null && status == 1;
    }
    
    /**
     * 激活分类
     */
    public void activate() {
        this.status = 1;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 停用分类
     */
    public void deactivate() {
        this.status = 0;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 设置排序
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
        this.updatedAt = LocalDateTime.now();
    }
}
