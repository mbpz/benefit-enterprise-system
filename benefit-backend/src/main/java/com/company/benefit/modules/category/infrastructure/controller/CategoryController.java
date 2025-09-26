package com.company.benefit.modules.category.infrastructure.controller;

import com.company.benefit.shared.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    /**
     * 获取分类树
     */
    @PostMapping("/tree")
    public ApiResponse<Object> getCategoryTree() {
        log.info("获取分类树请求");
        try {
            // 创建模拟分类树数据
            List<Map<String, Object>> categories = new ArrayList<>();
            
            // 一级分类
            Map<String, Object> category1 = new HashMap<>();
            category1.put("id", 1L);
            category1.put("categoryName", "员工福利");
            category1.put("parentId", 0L);
            category1.put("level", 1);
            category1.put("sort", 1);
            category1.put("status", 1);
            
            List<Map<String, Object>> children1 = new ArrayList<>();
            // 二级分类
            Map<String, Object> subCategory1 = new HashMap<>();
            subCategory1.put("id", 11L);
            subCategory1.put("categoryName", "健康体检");
            subCategory1.put("parentId", 1L);
            subCategory1.put("level", 2);
            subCategory1.put("sort", 1);
            subCategory1.put("status", 1);
            children1.add(subCategory1);
            
            Map<String, Object> subCategory2 = new HashMap<>();
            subCategory2.put("id", 12L);
            subCategory2.put("categoryName", "节日礼品");
            subCategory2.put("parentId", 1L);
            subCategory2.put("level", 2);
            subCategory2.put("sort", 2);
            subCategory2.put("status", 1);
            children1.add(subCategory2);
            
            category1.put("children", children1);
            categories.add(category1);
            
            // 第二个一级分类
            Map<String, Object> category2 = new HashMap<>();
            category2.put("id", 2L);
            category2.put("categoryName", "团建活动");
            category2.put("parentId", 0L);
            category2.put("level", 1);
            category2.put("sort", 2);
            category2.put("status", 1);
            
            List<Map<String, Object>> children2 = new ArrayList<>();
            Map<String, Object> subCategory3 = new HashMap<>();
            subCategory3.put("id", 21L);
            subCategory3.put("categoryName", "户外拓展");
            subCategory3.put("parentId", 2L);
            subCategory3.put("level", 2);
            subCategory3.put("sort", 1);
            subCategory3.put("status", 1);
            children2.add(subCategory3);
            
            category2.put("children", children2);
            categories.add(category2);
            
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类树失败: " + e.getMessage());
        }
    }
}
