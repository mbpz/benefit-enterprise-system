package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类更新请求
 */
@Data
public class CategoryUpdateRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 父级分类ID，0表示一级分类
     */
    private Long parentId;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
}
