package com.company.benefit.modules.category.infrastructure.client;

import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryCreateRequest;
import com.company.benefit.modules.category.infrastructure.controller.CategoryController.CategoryUpdateRequest;
import com.company.benefit.shared.dubbo.CategoryDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 分类服务Dubbo客户端
 */
@Slf4j
@Component
public class CategoryDubboClient {

    @DubboReference
    private CategoryDubboService categoryDubboService;

    /**
     * 调用分类树服务
     */
    public List<Object> getCategoryTree() {
        log.info("调用分类服务获取分类树");
        return categoryDubboService.getCategoryTree();
    }

    /**
     * 调用创建分类服务
     */
    public Object createCategory(CategoryCreateRequest request) {
        log.info("调用分类服务创建分类: {}", request);
        
        // 转换为共享DTO
        com.company.benefit.shared.dto.CategoryCreateRequest sharedRequest = new com.company.benefit.shared.dto.CategoryCreateRequest();
        sharedRequest.setCategoryName(request.getCategoryName());
        sharedRequest.setParentId(request.getParentId());
        sharedRequest.setSortOrder(request.getSortOrder());
        
        return categoryDubboService.createCategory(sharedRequest);
    }

    /**
     * 调用更新分类服务
     */
    public Object updateCategory(CategoryUpdateRequest request) {
        log.info("调用分类服务更新分类: {}", request);
        
        // 转换为共享DTO
        com.company.benefit.shared.dto.CategoryUpdateRequest sharedRequest = new com.company.benefit.shared.dto.CategoryUpdateRequest();
        sharedRequest.setId(request.getId());
        sharedRequest.setCategoryName(request.getCategoryName());
        sharedRequest.setParentId(request.getParentId());
        sharedRequest.setSortOrder(request.getSortOrder());
        
        return categoryDubboService.updateCategory(sharedRequest);
    }

    /**
     * 调用删除分类服务
     */
    public void deleteCategory(Long categoryId) {
        log.info("调用分类服务删除分类: categoryId={}", categoryId);
        categoryDubboService.deleteCategory(categoryId);
    }

    /**
     * 调用获取可用商品服务
     */
    public Object getAvailableProducts(Long categoryId) {
        log.info("调用分类服务获取可用商品: categoryId={}", categoryId);
        return categoryDubboService.getAvailableProducts(categoryId);
    }
}
