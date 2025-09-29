package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类创建请求
 */
@Data
public class CategoryCreateRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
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
