package com.company.benefit.mall.gateway.modules.search.domain.entity;

import lombok.Data;

import java.util.List;

/**
 * 搜索结果实体
 */
@Data
public class SearchResult<T> {
    
    private List<T> items;
    
    private Long total;
    
    private Integer pageNum;
    
    private Integer pageSize;
    
    private Integer totalPages;
    
    private String keyword;
    
    private Long searchTime;
    
    private List<String> suggestions;
    
    private List<String> filters;
    
    /**
     * 计算总页数
     */
    public void calculateTotalPages() {
        if (total != null && pageSize != null && pageSize > 0) {
            totalPages = (int) Math.ceil((double) total / pageSize);
        }
    }
    
    /**
     * 判断是否有下一页
     */
    public boolean hasNextPage() {
        return pageNum != null && totalPages != null && pageNum < totalPages;
    }
    
    /**
     * 判断是否有上一页
     */
    public boolean hasPreviousPage() {
        return pageNum != null && pageNum > 1;
    }
    
    /**
     * 判断是否为空结果
     */
    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
}
