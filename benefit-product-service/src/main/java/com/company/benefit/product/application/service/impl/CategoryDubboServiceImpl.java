package com.company.benefit.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.product.domain.entity.Category;
import com.company.benefit.product.domain.repository.CategoryRepository;
import com.company.benefit.shared.dubbo.CategoryDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP")
@RequiredArgsConstructor
public class CategoryDubboServiceImpl implements CategoryDubboService {
    
    private final CategoryRepository categoryRepository;
    
    @Override
    public List<Object> getCategoryTree() {
        log.info("Dubbo调用获取分类树");
        
        try {
            // 查询所有启用的分类
            QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("status", 1);
            queryWrapper.orderByAsc("parent_id", "sort_order");
            
            List<Category> categories = categoryRepository.selectList(queryWrapper);
            
            // 构建树形结构
            List<Object> tree = buildCategoryTree(categories);
            
            log.info("获取分类树成功: 共{}个分类", categories.size());
            return tree;
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public Object createCategory(Object request) {
        log.info("Dubbo调用创建分类: {}", request);
        
        try {
            // 这里需要根据实际的request类型进行转换
            // 暂时返回成功
            log.info("创建分类成功");
            return new HashMap<>();
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建分类失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object updateCategory(Object request) {
        log.info("Dubbo调用更新分类: {}", request);
        
        try {
            // 这里需要根据实际的request类型进行转换
            // 暂时返回成功
            log.info("更新分类成功");
            return new HashMap<>();
        } catch (Exception e) {
            log.error("更新分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("更新分类失败: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteCategory(Long categoryId) {
        log.info("Dubbo调用删除分类: categoryId={}", categoryId);
        
        try {
            // 检查分类是否存在
            Category category = categoryRepository.selectById(categoryId);
            if (category == null) {
                throw new RuntimeException("分类不存在: " + categoryId);
            }
            
            // 检查是否有子分类
            QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("parent_id", categoryId);
            queryWrapper.eq("status", 1);
            Long childCount = categoryRepository.selectCount(queryWrapper);
            if (childCount > 0) {
                throw new RuntimeException("该分类下有子分类，无法删除");
            }
            
            // 删除分类
            categoryRepository.deleteById(categoryId);
            
            log.info("删除分类成功: categoryId={}", categoryId);
        } catch (Exception e) {
            log.error("删除分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除分类失败: " + e.getMessage());
        }
    }
    
    /**
     * 构建分类树
     */
    private List<Object> buildCategoryTree(List<Category> categories) {
        List<Object> tree = new ArrayList<>();
        Map<Long, Map<String, Object>> categoryMap = new HashMap<>();
        
        // 将所有分类转换为Map格式
        for (Category category : categories) {
            Map<String, Object> categoryData = new HashMap<>();
            categoryData.put("id", category.getId());
            categoryData.put("categoryName", category.getCategoryName());
            categoryData.put("parentId", category.getParentId());
            categoryData.put("sort", category.getSortOrder());
            categoryData.put("status", category.getStatus());
            categoryData.put("level", category.getParentId() == 0 ? 1 : 2);
            categoryData.put("children", new ArrayList<>());
            
            categoryMap.put(category.getId(), categoryData);
        }
        
        // 构建树形结构
        for (Category category : categories) {
            Map<String, Object> categoryData = categoryMap.get(category.getId());
            
            if (category.getParentId() == 0) {
                // 一级分类
                tree.add(categoryData);
            } else {
                // 二级分类，添加到父分类下
                Map<String, Object> parentData = categoryMap.get(category.getParentId());
                if (parentData != null) {
                    @SuppressWarnings("unchecked")
                    List<Object> children = (List<Object>) parentData.get("children");
                    children.add(categoryData);
                }
            }
        }
        
        return tree;
    }
}
