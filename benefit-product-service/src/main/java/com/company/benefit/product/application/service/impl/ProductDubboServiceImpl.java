package com.company.benefit.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.product.domain.entity.Product;
import com.company.benefit.product.domain.repository.ProductRepository;
import com.company.benefit.product.domain.service.CategoryValidationService;
import com.company.benefit.shared.dubbo.ProductDubboService;
import com.company.benefit.shared.dto.ProductQueryRequest;
import com.company.benefit.shared.dto.ProductQueryResponse;
import com.company.benefit.shared.dto.ProductCreateRequest;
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
 * 商品服务Dubbo实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP", interfaceClass = ProductDubboService.class)
@RequiredArgsConstructor
public class ProductDubboServiceImpl implements ProductDubboService {
    
    private final ProductRepository productRepository;
    private final CategoryValidationService categoryValidationService;
    
    @Override
    public ProductQueryResponse queryProducts(ProductQueryRequest request) {
        log.info("Dubbo调用查询产品列表: {}", request);
        
        try {
            // 构建查询条件
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            
            if (request.getProductName() != null && !request.getProductName().trim().isEmpty()) {
                queryWrapper.like("product_name", request.getProductName());
            }
            
            if (request.getProductCode() != null && !request.getProductCode().trim().isEmpty()) {
                queryWrapper.like("product_code", request.getProductCode());
            }
            
            if (request.getStatus() != null) {
                queryWrapper.eq("status", request.getStatus());
            }
            
            if (request.getCategoryId() != null) {
                queryWrapper.eq("category_id", request.getCategoryId());
            }
            
            // 按创建时间倒序排列
            queryWrapper.orderByDesc("created_at");
            
            // 分页查询
            Page<Product> page = new Page<>(request.getPageNum(), request.getPageSize());
            Page<Product> result = productRepository.selectPage(page, queryWrapper);
            
            // 构建响应 - 将Product实体转换为Map
            ProductQueryResponse response = new ProductQueryResponse();
            List<Map<String, Object>> productMaps = new ArrayList<>();
            for (Product product : result.getRecords()) {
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
                productMaps.add(productMap);
            }
            response.setProducts(new ArrayList<>(productMaps));
            response.setTotal(result.getTotal());
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            
            log.info("查询产品列表成功: 共{}条记录", result.getTotal());
            return response;
        } catch (Exception e) {
            log.error("查询产品列表失败: {}", e.getMessage(), e);
            // 返回空结果而不是抛出异常
            ProductQueryResponse response = new ProductQueryResponse();
            response.setProducts(java.util.Collections.emptyList());
            response.setTotal(0L);
            response.setPageNum(request.getPageNum());
            response.setPageSize(request.getPageSize());
            return response;
        }
    }
    
    @Override
    public Object getProductById(Long productId) {
        log.info("Dubbo调用获取产品详情: productId={}", productId);
        // TODO: 实现获取产品详情逻辑
        return null;
    }
    
    @Override
    public Object createProduct(ProductCreateRequest request) {
        log.info("Dubbo调用创建产品: {}", request);
        
        try {
            // 验证分类ID是否存在
            if (!categoryValidationService.validateCategoryExists(request.getCategoryId())) {
                throw new RuntimeException("商品分类不存在: " + request.getCategoryId());
            }
            
            // 验证分类是否启用
            if (!categoryValidationService.validateCategoryEnabled(request.getCategoryId())) {
                throw new RuntimeException("商品分类已禁用: " + request.getCategoryId());
            }
            
            // 检查商品编码是否已存在
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("product_code", request.getProductCode());
            Product existingProduct = productRepository.selectOne(queryWrapper);
            if (existingProduct != null) {
                throw new RuntimeException("商品编码已存在: " + request.getProductCode());
            }
            
            // 创建商品实体
            Product product = new Product();
            product.setProductName(request.getProductName());
            product.setProductCode(request.getProductCode());
            product.setCategoryId(request.getCategoryId());
            product.setPrice(request.getPrice());
            product.setOriginalPrice(request.getOriginalPrice());
            product.setStock(request.getStock());
            product.setUnit(request.getUnit());
            product.setStatus(request.getStatus());
            product.setImageUrl(request.getImageUrl());
            product.setDescription(request.getDescription());
            product.setSpecification(request.getSpecification());
            product.setCreatedAt(LocalDateTime.now());
            product.setUpdatedAt(LocalDateTime.now());
            
            // 保存到数据库
            productRepository.insert(product);
            
            log.info("创建产品成功: id={}, name={}", product.getId(), product.getProductName());
            return product;
        } catch (Exception e) {
            log.error("创建产品失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建产品失败: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteProduct(Long productId) {
        log.info("Dubbo调用删除产品: productId={}", productId);
        
        try {
            // 检查商品是否存在
            Product product = productRepository.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在: " + productId);
            }
            
            // 删除商品
            productRepository.deleteById(productId);
            
            log.info("删除产品成功: productId={}", productId);
        } catch (Exception e) {
            log.error("删除产品失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除产品失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object getAvailableProducts(Long categoryId) {
        log.info("Dubbo调用获取可用商品: categoryId={}", categoryId);
        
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
            
            log.info("获取可用商品成功: categoryId={}, 商品数量={}", categoryId, productList.size());
            return productList;
        } catch (Exception e) {
            log.error("获取可用商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取可用商品失败: " + e.getMessage());
        }
    }
    
    @Override
    public Object searchProducts(String productCode) {
        log.info("Dubbo调用搜索商品: productCode={}", productCode);
        
        try {
            // 根据商品编码搜索商品
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.like("product_code", productCode);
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
            
            log.info("搜索商品成功: productCode={}, 商品数量={}", productCode, productList.size());
            return productList;
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage(), e);
            throw new RuntimeException("搜索商品失败: " + e.getMessage());
        }
    }
}
