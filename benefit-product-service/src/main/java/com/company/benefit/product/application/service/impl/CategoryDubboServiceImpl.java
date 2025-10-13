package com.company.benefit.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.product.domain.entity.Category;
import com.company.benefit.product.domain.entity.Product;
import com.company.benefit.product.domain.repository.CategoryRepository;
import com.company.benefit.product.domain.repository.ProductRepository;
import com.company.benefit.shared.dto.CategoryCreateRequest;
import com.company.benefit.shared.dto.CategoryUpdateRequest;
import com.company.benefit.shared.dubbo.CategoryDubboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = CategoryDubboService.class)
@RequiredArgsConstructor
public class CategoryDubboServiceImpl implements CategoryDubboService {
    
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    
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
    public Object createCategory(CategoryCreateRequest request) {
        log.info("Dubbo调用创建分类: {}", request);
        
        try {
            // 验证分类名称是否已存在
            QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_name", request.getCategoryName());
            queryWrapper.eq("parent_id", request.getParentId());
            Category existingCategory = categoryRepository.selectOne(queryWrapper);
            if (existingCategory != null) {
                throw new RuntimeException("该分类名称已存在");
            }
            
            // 创建分类实体
            Category category = new Category();
            category.setCategoryName(request.getCategoryName());
            category.setParentId(request.getParentId());
            category.setSortOrder(request.getSortOrder());
            category.setStatus(1); // 默认启用
            category.setCreatedAt(LocalDateTime.now());
            category.setUpdatedAt(LocalDateTime.now());
            
            // 保存到数据库
            categoryRepository.insert(category);
            
            log.info("创建分类成功: categoryId={}", category.getId());
            return category;
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建分类失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object updateCategory(CategoryUpdateRequest request) {
        log.info("Dubbo调用更新分类: {}", request);
        
        try {
            // 检查分类是否存在
            Category category = categoryRepository.selectById(request.getId());
            if (category == null) {
                throw new RuntimeException("分类不存在: " + request.getId());
            }
            
            // 验证分类名称是否已存在（排除自己）
            QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_name", request.getCategoryName());
            queryWrapper.eq("parent_id", request.getParentId());
            queryWrapper.ne("id", request.getId());
            Category existingCategory = categoryRepository.selectOne(queryWrapper);
            if (existingCategory != null) {
                throw new RuntimeException("该分类名称已存在");
            }
            
            // 更新分类信息
            category.setCategoryName(request.getCategoryName());
            category.setParentId(request.getParentId());
            category.setSortOrder(request.getSortOrder());
            category.setUpdatedAt(LocalDateTime.now());
            
            // 保存到数据库
            categoryRepository.updateById(category);
            
            log.info("更新分类成功: categoryId={}", category.getId());
            return category;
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
    
    @Override
    public Object getAvailableProducts(Long categoryId) {
        log.info("Dubbo调用获取分类可用商品: categoryId={}", categoryId);
        
        try {
            // 查询该分类下的所有商品
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_id", categoryId);
            queryWrapper.eq("status", 1); // 只查询上架的商品
            queryWrapper.orderByDesc("created_at");
            
            List<Product> products = productRepository.selectList(queryWrapper);
            
            // 转换为Map格式返回
            List<Map<String, Object>> productList = new ArrayList<>();
            for (Product product : products) {
                Map<String, Object> productMap = new HashMap<>();
                productMap.put("id", product.getId());
                productMap.put("productName", product.getProductName());
                productMap.put("productCode", product.getProductCode());
                productMap.put("price", product.getPrice());
                productMap.put("originalPrice", product.getOriginalPrice());
                productMap.put("stock", product.getStock());
                productMap.put("unit", product.getUnit());
                productMap.put("imageUrl", product.getImageUrl());
                productMap.put("description", product.getDescription());
                productMap.put("specification", product.getSpecification());
                productMap.put("categoryId", product.getCategoryId());
                productMap.put("status", product.getStatus());
                productMap.put("createdAt", product.getCreatedAt());
                productMap.put("updatedAt", product.getUpdatedAt());
                productList.add(productMap);
            }
            
            log.info("获取分类可用商品成功: categoryId={}, 商品数量={}", categoryId, productList.size());
            return productList;
        } catch (Exception e) {
            log.error("获取分类可用商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取分类可用商品失败: " + e.getMessage());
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
