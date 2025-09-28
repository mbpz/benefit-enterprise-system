package com.company.benefit.product.domain.service.impl;

import com.company.benefit.product.domain.service.CategoryValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * 分类验证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryValidationServiceImpl implements CategoryValidationService {
    
    private final JdbcTemplate jdbcTemplate;
    
    @Override
    public boolean validateCategoryExists(Long categoryId) {
        if (categoryId == null) {
            return false;
        }
        
        try {
            String sql = "SELECT COUNT(1) FROM product_category WHERE id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, categoryId);
            boolean exists = count != null && count > 0;
            log.info("验证分类ID {} 是否存在: {}", categoryId, exists);
            return exists;
        } catch (Exception e) {
            log.error("验证分类ID {} 是否存在时发生错误: {}", categoryId, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean validateCategoryEnabled(Long categoryId) {
        if (categoryId == null) {
            return false;
        }
        
        try {
            String sql = "SELECT COUNT(1) FROM product_category WHERE id = ? AND status = 1";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, categoryId);
            boolean enabled = count != null && count > 0;
            log.info("验证分类ID {} 是否启用: {}", categoryId, enabled);
            return enabled;
        } catch (Exception e) {
            log.error("验证分类ID {} 是否启用时发生错误: {}", categoryId, e.getMessage(), e);
            return false;
        }
    }
}
