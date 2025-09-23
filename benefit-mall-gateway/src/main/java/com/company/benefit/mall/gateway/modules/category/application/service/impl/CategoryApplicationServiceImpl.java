package com.company.benefit.mall.gateway.modules.category.application.service.impl;

import com.company.benefit.mall.gateway.modules.category.application.service.CategoryApplicationService;
import com.company.benefit.mall.gateway.modules.category.domain.entity.Category;
import com.company.benefit.mall.gateway.modules.category.domain.service.CategoryDomainService;
import com.company.benefit.mall.gateway.modules.category.infrastructure.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryApplicationServiceImpl implements CategoryApplicationService {
    
    private final CategoryRepository categoryRepository;
    private final CategoryDomainService categoryDomainService;
    
    @Override
    @Cacheable(value = "categoryList")
    public List<Category> getAllCategories() {
        log.info("获取所有分类");
        return categoryRepository.findAll();
    }
    
    @Override
    @Cacheable(value = "categoryTree")
    public List<Category> getCategoryTree() {
        log.info("获取分类树");
        List<Category> allCategories = categoryRepository.findAll();
        return categoryDomainService.buildCategoryTree(allCategories);
    }
    
    @Override
    public Category getCategoryById(Long id) {
        log.info("根据ID获取分类: {}", id);
        return categoryRepository.findById(id);
    }
    
    @Override
    public List<Category> getChildCategories(Long parentId) {
        log.info("获取子分类: {}", parentId);
        List<Category> allCategories = categoryRepository.findAll();
        return categoryDomainService.getChildCategories(parentId, allCategories);
    }
    
    @Override
    public List<Category> getCategoryPath(Long categoryId) {
        log.info("获取分类路径: {}", categoryId);
        List<Category> allCategories = categoryRepository.findAll();
        return categoryDomainService.getCategoryPath(categoryId, allCategories);
    }
}
