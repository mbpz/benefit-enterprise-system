package com.company.benefit.mall.gateway.modules.category.infrastructure.repository.impl;

import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;
import com.company.benefit.mall.gateway.modules.category.infrastructure.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 分类仓储实现
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {
    
    private final WebClient.Builder webClientBuilder;
    private final String backendBaseUrl = "http://localhost:8080";
    
    @Override
    public List<Category> findAll() {
        log.info("从后端服务获取所有分类");
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(backendBaseUrl).build();
            
            Mono<Map<String, Object>> response = webClient
                .post()
                .uri("/api/categories/list")
                .bodyValue(Map.of())
                .retrieve()
                .bodyToMono(Map.class);
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.get("data") != null) {
                List<Map<String, Object>> categories = (List<Map<String, Object>>) result.get("data");
                return categories.stream()
                    .map(this::convertToCategory)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return List.of();
        } catch (Exception e) {
            log.error("获取分类列表失败: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    @Override
    public Category findById(Long id) {
        log.info("从后端服务获取分类: {}", id);
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(backendBaseUrl).build();
            
            Mono<Map<String, Object>> response = webClient
                .post()
                .uri("/api/categories/detail")
                .bodyValue(Map.of("id", id))
                .retrieve()
                .bodyToMono(Map.class);
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.get("data") != null) {
                Map<String, Object> category = (Map<String, Object>) result.get("data");
                return convertToCategory(category);
            }
            
            return null;
        } catch (Exception e) {
            log.error("获取分类详情失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<Category> findByParentId(Long parentId) {
        log.info("从后端服务获取子分类: {}", parentId);
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(backendBaseUrl).build();
            
            Mono<Map<String, Object>> response = webClient
                .post()
                .uri("/api/categories/children")
                .bodyValue(Map.of("parentId", parentId))
                .retrieve()
                .bodyToMono(Map.class);
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.get("data") != null) {
                List<Map<String, Object>> categories = (List<Map<String, Object>>) result.get("data");
                return categories.stream()
                    .map(this::convertToCategory)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return List.of();
        } catch (Exception e) {
            log.error("获取子分类失败: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    @Override
    public List<Category> findByStatus(Integer status) {
        log.info("从后端服务获取分类: status={}", status);
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(backendBaseUrl).build();
            
            Mono<Map<String, Object>> response = webClient
                .post()
                .uri("/api/categories/list")
                .bodyValue(Map.of("status", status))
                .retrieve()
                .bodyToMono(Map.class);
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.get("data") != null) {
                List<Map<String, Object>> categories = (List<Map<String, Object>>) result.get("data");
                return categories.stream()
                    .map(this::convertToCategory)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return List.of();
        } catch (Exception e) {
            log.error("获取分类列表失败: {}", e.getMessage(), e);
            return List.of();
        }
    }
    
    private Category convertToCategory(Map<String, Object> data) {
        Category category = new Category();
        category.setId(getLongValue(data, "id"));
        category.setCategoryName(getStringValue(data, "categoryName"));
        category.setParentId(getLongValue(data, "parentId"));
        category.setSortOrder(getIntegerValue(data, "sortOrder"));
        category.setStatus(getIntegerValue(data, "status"));
        category.setIcon(getStringValue(data, "icon"));
        category.setDescription(getStringValue(data, "description"));
        category.setCreatedAt(getLocalDateTimeValue(data, "createdAt"));
        category.setUpdatedAt(getLocalDateTimeValue(data, "updatedAt"));
        return category;
    }
    
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }
    
    private Integer getIntegerValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }
    
    private java.time.LocalDateTime getLocalDateTimeValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof String) {
            try {
                return java.time.LocalDateTime.parse((String) value);
            } catch (Exception e) {
                log.warn("解析时间失败: {}", value);
            }
        }
        return null;
    }
}
