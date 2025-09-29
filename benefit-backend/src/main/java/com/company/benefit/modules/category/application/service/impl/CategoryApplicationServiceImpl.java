package com.company.benefit.modules.category.application.service.impl;

import com.company.benefit.modules.category.application.service.CategoryApplicationService;
import com.company.benefit.modules.category.infrastructure.client.CategoryDubboClient;
import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryCreateRequest;
import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 分类应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryApplicationServiceImpl implements CategoryApplicationService {

    private final CategoryDubboClient categoryDubboClient;

    @Override
    public Object getCategoryTree() {
        log.info("获取分类树");

        try {
            return categoryDubboClient.getCategoryTree();
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取分类树失败: " + e.getMessage());
        }
    }

    @Override
    public Object createCategory(CategoryCreateRequest request) {
        log.info("创建分类: {}", request);

        try {
            return categoryDubboClient.createCategory(request);
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建分类失败: " + e.getMessage());
        }
    }

    @Override
    public Object updateCategory(CategoryUpdateRequest request) {
        log.info("更新分类: {}", request);

        try {
            return categoryDubboClient.updateCategory(request);
        } catch (Exception e) {
            log.error("更新分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("更新分类失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteCategory(Long categoryId) {
        log.info("删除分类: categoryId={}", categoryId);

        try {
            categoryDubboClient.deleteCategory(categoryId);
        } catch (Exception e) {
            log.error("删除分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除分类失败: " + e.getMessage());
        }
    }

    @Override
    public Object getAvailableProducts(Long categoryId) {
        log.info("获取分类可用商品: categoryId={}", categoryId);

        try {
            return categoryDubboClient.getAvailableProducts(categoryId);
        } catch (Exception e) {
            log.error("获取分类可用商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取分类可用商品失败: " + e.getMessage());
        }
    }
}
