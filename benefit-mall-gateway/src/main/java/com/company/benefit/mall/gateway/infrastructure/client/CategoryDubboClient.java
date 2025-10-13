package com.company.benefit.mall.gateway.infrastructure.client;

import com.company.benefit.shared.dubbo.CategoryDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 分类服务Dubbo客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryDubboClient {
    
    @DubboReference
    private CategoryDubboService categoryDubboService;
    
    /**
     * 获取分类树
     */
    public List<Object> getCategoryTree() {
        log.info("调用分类服务获取分类树");
        return categoryDubboService.getCategoryTree();
    }
    
    /**
     * 获取分类下的可用商品
     */
    public Object getAvailableProducts(Long categoryId) {
        log.info("调用分类服务获取可用商品: categoryId={}", categoryId);
        return categoryDubboService.getAvailableProducts(categoryId);
    }
}
