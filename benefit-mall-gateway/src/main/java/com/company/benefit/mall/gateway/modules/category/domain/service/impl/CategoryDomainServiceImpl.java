package com.company.benefit.mall.gateway.modules.category.domain.service.impl;

import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;
import com.company.benefit.mall.gateway.modules.category.domain.service.CategoryDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类领域服务实现
 */
@Slf4j
@Service
public class CategoryDomainServiceImpl implements CategoryDomainService {
    
    @Override
    public List<Category> buildCategoryTree(List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 按父ID分组
        Map<Long, List<Category>> categoryMap = categories.stream()
            .collect(Collectors.groupingBy(category -> 
                category.getParentId() == null ? 0L : category.getParentId()));
        
        // 构建树结构
        List<Category> rootCategories = categoryMap.getOrDefault(0L, new ArrayList<>());
        for (Category rootCategory : rootCategories) {
            buildChildren(rootCategory, categoryMap);
        }
        
        return rootCategories;
    }
    
    private void buildChildren(Category parent, Map<Long, List<Category>> categoryMap) {
        List<Category> children = categoryMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            for (Category child : children) {
                buildChildren(child, categoryMap);
            }
        }
    }
    
    @Override
    public List<Category> getCategoryPath(Long categoryId, List<Category> allCategories) {
        List<Category> path = new ArrayList<>();
        Category current = findCategoryById(categoryId, allCategories);
        
        while (current != null) {
            path.add(0, current);
            if (current.getParentId() == null || current.getParentId() == 0) {
                break;
            }
            current = findCategoryById(current.getParentId(), allCategories);
        }
        
        return path;
    }
    
    @Override
    public boolean validateCategoryLevel(Category category, List<Category> allCategories) {
        if (category.getParentId() == null || category.getParentId() == 0) {
            return true; // 根分类
        }
        
        Category parent = findCategoryById(category.getParentId(), allCategories);
        if (parent == null) {
            return false; // 父分类不存在
        }
        
        // 检查层级深度（最多3级）
        List<Category> path = getCategoryPath(category.getParentId(), allCategories);
        return path.size() < 3;
    }
    
    @Override
    public List<Category> getChildCategories(Long parentId, List<Category> allCategories) {
        return allCategories.stream()
            .filter(category -> parentId.equals(category.getParentId()))
            .collect(Collectors.toList());
    }
    
    private Category findCategoryById(Long id, List<Category> categories) {
        return categories.stream()
            .filter(category -> id.equals(category.getId()))
            .findFirst()
            .orElse(null);
    }
}
