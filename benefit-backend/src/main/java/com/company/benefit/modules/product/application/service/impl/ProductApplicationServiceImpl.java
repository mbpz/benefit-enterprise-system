package com.company.benefit.modules.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.product.application.dto.ProductCreateRequest;
import com.company.benefit.modules.product.application.dto.ProductQueryRequest;
import com.company.benefit.modules.product.infrastructure.controller.ProductController;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import com.company.benefit.modules.product.domain.repository.ProductRepository;
import com.company.benefit.modules.product.domain.repository.ProductCategoryRepository;
import com.company.benefit.modules.product.domain.service.ProductDomainService;
import com.company.benefit.modules.shared.domain.event.DomainEventPublisher;
import com.company.benefit.modules.shared.domain.exception.ProductNotFoundException;
import com.company.benefit.modules.shared.domain.exception.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductApplicationServiceImpl implements ProductApplicationService {
    
    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductDomainService productDomainService;
    private final DomainEventPublisher domainEventPublisher;
    
    @Override
    public List<Product> getProductList(ProductController.ProductQueryRequest request) {
        log.info("获取商品列表: {}", request);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            queryWrapper.like("product_name", request.getKeyword())
                       .or()
                       .like("description", request.getKeyword());
        }
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq("category_id", request.getCategoryId());
        }
        
        // 状态筛选
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        // 排序
        queryWrapper.orderByDesc("created_at");
        
        // 分页
        Page<Product> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Product> result = productRepository.selectPage(page, queryWrapper);
        
        log.info("获取商品列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Product getProductById(Long id) {
        log.info("获取商品详情: id={}", id);
        
        Product product = productRepository.selectById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        
        log.info("获取商品详情成功: {}", product.getProductName());
        return product;
    }
    
    @Override
    @Transactional
    public Product createProduct(Product product) {
        log.info("创建商品: {}", product.getProductName());
        
        // 验证分类是否存在
        ProductCategory category = productCategoryRepository.selectById(product.getCategoryId());
        if (category == null) {
            throw new RuntimeException("商品分类不存在");
        }
        
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        
        // 业务规则验证
        if (!productDomainService.validateProduct(product)) {
            throw new RuntimeException("商品信息不符合业务规则");
        }
        
        // 保存商品
        productRepository.insert(product);
        
        log.info("创建商品成功: id={}, name={}", product.getId(), product.getProductName());
        return product;
    }
    
    @Override
    @Transactional
    public Product updateProduct(Product product) {
        log.info("更新商品: id={}, name={}", product.getId(), product.getProductName());
        
        // 检查商品是否存在
        Product existingProduct = productRepository.selectById(product.getId());
        if (existingProduct == null) {
            throw new ProductNotFoundException(product.getId());
        }
        
        // 业务规则验证
        if (!productDomainService.validateProduct(product)) {
            throw new RuntimeException("商品信息不符合业务规则");
        }
        
        // 更新商品
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("更新商品成功: id={}", product.getId());
        return product;
    }
    
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.info("删除商品: id={}", id);
        
        Product product = productRepository.selectById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        
        // 检查是否可以删除
        if (!productDomainService.canDeleteProduct(product)) {
            throw new RuntimeException("商品正在使用中，无法删除");
        }
        
        productRepository.deleteById(id);
        
        log.info("删除商品成功: id={}", id);
    }
    
    @Override
    @Transactional
    public void putOnSale(Long id) {
        log.info("上架商品: id={}", id);
        
        Product product = productRepository.selectById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        
        // 检查是否可以上架
        if (!productDomainService.canPutOnSale(product)) {
            throw new RuntimeException("商品不符合上架条件");
        }
        
        product.setStatus(1);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("上架商品成功: id={}", id);
    }
    
    @Override
    @Transactional
    public void takeOffSale(Long id) {
        log.info("下架商品: id={}", id);
        
        Product product = productRepository.selectById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        
        product.setStatus(0);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("下架商品成功: id={}", id);
    }
    
    @Override
    public List<ProductCategory> getCategoryList() {
        log.info("获取分类列表");
        
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order")
                   .orderByAsc("id");
        
        List<ProductCategory> categories = productCategoryRepository.selectList(queryWrapper);
        
        log.info("获取分类列表成功，共{}个分类", categories.size());
        return categories;
    }
    
    @Override
    @Transactional
    public ProductCategory createCategory(ProductCategory category) {
        log.info("创建分类: {}", category.getCategoryName());
        
        // 业务规则验证
        if (!productDomainService.validateCategory(category)) {
            throw new RuntimeException("分类信息不符合业务规则");
        }
        
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        
        productCategoryRepository.insert(category);
        
        log.info("创建分类成功: id={}, name={}", category.getId(), category.getCategoryName());
        return category;
    }
    
    
    @Override
    @Transactional
    public ProductCategory updateCategory(ProductCategory category) {
        log.info("更新分类: id={}, name={}", category.getId(), category.getCategoryName());
        
        // 检查分类是否存在
        ProductCategory existingCategory = productCategoryRepository.selectById(category.getId());
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 业务规则验证
        if (!productDomainService.validateCategory(category)) {
            throw new RuntimeException("分类信息不符合业务规则");
        }
        
        category.setUpdatedAt(LocalDateTime.now());
        productCategoryRepository.updateById(category);
        
        log.info("更新分类成功: id={}, name={}", category.getId(), category.getCategoryName());
        return category;
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        log.info("删除分类: id={}", id);
        
        // 检查分类是否存在
        ProductCategory category = productCategoryRepository.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 检查是否有子分类
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        List<ProductCategory> children = productCategoryRepository.selectList(queryWrapper);
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子分类，无法删除");
        }
        
        // 检查是否有商品使用该分类
        QueryWrapper<Product> productQueryWrapper = new QueryWrapper<>();
        productQueryWrapper.eq("category_id", id);
        List<Product> products = productRepository.selectList(productQueryWrapper);
        if (!products.isEmpty()) {
            throw new RuntimeException("存在商品使用该分类，无法删除");
        }
        
        productCategoryRepository.deleteById(id);
        
        log.info("删除分类成功: id={}", id);
    }
    
    @Override
    @Transactional
    public void reduceStock(Long productId, Integer quantity) {
        log.info("减少库存: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        product.setStock(product.getStock() - quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("减少库存成功: productId={}, quantity={}", productId, quantity);
    }
    
    @Override
    @Transactional
    public void increaseStock(Long productId, Integer quantity) {
        log.info("增加库存: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        product.setStock(product.getStock() + quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("增加库存成功: productId={}, quantity={}", productId, quantity);
    }
}
