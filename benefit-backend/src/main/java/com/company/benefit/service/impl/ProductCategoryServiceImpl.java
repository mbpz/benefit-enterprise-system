package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.Product;
import com.company.benefit.model.ProductCategory;
import com.company.benefit.repository.ProductCategoryRepository;
import com.company.benefit.repository.ProductRepository;
import com.company.benefit.service.ProductCategoryService;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final RedisUtil redisUtil;

    @Override
    @Transactional
    public ProductCategory createCategory(ProductCategory category) {
        // 验证父分类是否存在
        if (category.getParentId() != 0) {
            ProductCategory parent = categoryRepository.selectById(category.getParentId());
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
        }
        
        categoryRepository.insert(category);
        
        // 清除分类缓存
        redisUtil.del("category:tree");
        
        return category;
    }

    @Override
    @Transactional
    public ProductCategory updateCategory(Long id, ProductCategory category) {
        ProductCategory existingCategory = categoryRepository.selectById(id);
        if (existingCategory == null) {
            throw new BusinessException("分类不存在");
        }
        
        category.setId(id);
        categoryRepository.updateById(category);
        
        // 清除分类缓存
        redisUtil.del("category:tree");
        
        return category;
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        List<ProductCategory> children = categoryRepository.selectByParentId(id);
        if (!children.isEmpty()) {
            throw new BusinessException("该分类下存在子分类，无法删除");
        }
        
        // 检查是否有商品
        long productCount = productRepository.count(
            new QueryWrapper<Product>().eq("category_id", id)
        );
        if (productCount > 0) {
            throw new BusinessException("该分类下存在商品，无法删除");
        }
        
        categoryRepository.deleteById(id);
        
        // 清除分类缓存
        redisUtil.del("category:tree");
    }

    @Override
    public ProductCategory getCategoryById(Long id) {
        return categoryRepository.selectById(id);
    }

    @Override
    public List<ProductCategory> getCategoryList() {
        String cacheKey = "category:list";
        
        // 先从缓存获取
        List<ProductCategory> categories = redisUtil.get(cacheKey, List.class);
        if (categories != null) {
            return categories;
        }
        
        // 缓存不存在，从数据库查询
        categories = categoryRepository.selectList(new QueryWrapper<ProductCategory>()
                .orderByAsc("sort_order", "id"));
        
        // 缓存结果
        redisUtil.set(cacheKey, categories, 3600); // 缓存1小时
        
        return categories;
    }

    @Override
    public List<ProductCategory> getCategoryTree() {
        String cacheKey = "category:tree";
        
        // 先从缓存获取
        List<ProductCategory> categoryTree = redisUtil.get(cacheKey, List.class);
        if (categoryTree != null) {
            return categoryTree;
        }
        
        // 缓存不存在，从数据库查询并构建树形结构
        List<ProductCategory> allCategories = categoryRepository.selectList(new QueryWrapper<ProductCategory>()
                .orderByAsc("sort_order", "id"));
        categoryTree = buildCategoryTree(allCategories, 0L);
        
        // 缓存结果
        redisUtil.set(cacheKey, categoryTree, 3600);
        
        return categoryTree;
    }

    @Override
    public List<ProductCategory> getChildCategories(Long parentId) {
        return categoryRepository.selectByParentId(parentId);
    }
    
    /**
     * 构建分类树形结构
     */
    private List<ProductCategory> buildCategoryTree(List<ProductCategory> categories, Long parentId) {
        return categories.stream()
            .filter(category -> category.getParentId().equals(parentId))
            .peek(category -> {
                // 递归设置子分类
                category.setChildren(buildCategoryTree(categories, category.getId()));
            })
            .collect(Collectors.toList());
    }
}