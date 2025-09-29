package com.company.benefit.modules.category.infrastructure.controller;

import com.company.benefit.modules.category.application.service.CategoryApplicationService;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 分类管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryApplicationService categoryApplicationService;
    
    /**
     * 获取分类树
     */
    @PostMapping("/tree")
    public ApiResponse<Object> getCategoryTree() {
        log.info("获取分类树请求");
        try {
            Object result = categoryApplicationService.getCategoryTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }
}
