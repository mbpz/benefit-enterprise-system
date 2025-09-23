package com.company.benefit.mall.gateway.modules.category.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类领域实体
 */
@Data
public class Category {
    
    private Long id;
    
    private String categoryName;
    
    private Long parentId;
    
    private Integer sortOrder;
    
    private Integer status;
    
    private String icon;
    
    private String description;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private List<Category> children;
    
    /**
     * 判断是否为根分类
     */
    public boolean isRoot() {
        return parentId == null || parentId == 0;
    }
    
    /**
     * 判断是否为叶子分类
     */
    public boolean isLeaf() {
        // 这里需要根据业务逻辑判断，暂时返回false
        return false;
    }
    
    /**
     * 判断分类是否启用
     */
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
