package com.company.benefit.mall.gateway.modules.search.domain.service;

import com.company.benefit.mall.gateway.modules.search.domain.entity.SearchResult;

import java.util.List;

/**
 * 搜索领域服务
 */
public interface SearchDomainService {
    
    /**
     * 构建搜索建议
     */
    List<String> buildSearchSuggestions(String keyword, List<String> historyKeywords);
    
    /**
     * 分析搜索关键词
     */
    List<String> analyzeKeywords(String keyword);
    
    /**
     * 计算搜索相关性
     */
    Double calculateRelevance(String keyword, String content);
    
    /**
     * 过滤搜索结果
     */
    <T> List<T> filterResults(List<T> results, String filterType, Object filterValue);
    
    /**
     * 排序搜索结果
     */
    <T> List<T> sortResults(List<T> results, String sortBy);
}
