package com.company.benefit.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.product.application.service.ProductApplicationService;
import com.company.benefit.product.domain.entity.Product;
import com.company.benefit.product.domain.repository.ProductRepository;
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
    
    @Override
    public List<Product> getProductList(Long categoryId, String keyword, Integer pageNum, Integer pageSize) {
        log.info("获取商品列表: categoryId={}, keyword={}, pageNum={}, pageSize={}", 
                categoryId, keyword, pageNum, pageSize);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 只显示上架的商品
        queryWrapper.eq("status", 1);
        
        // 分类筛选
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like("product_name", keyword)
                       .or()
                       .like("description", keyword);
        }
        
        // 排序
        queryWrapper.orderByDesc("created_at");
        
        // 分页
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productRepository.selectPage(page, queryWrapper);
        
        log.info("获取商品列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Product getProductById(Long productId) {
        log.info("获取商品详情: productId={}", productId);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 只返回上架的商品
        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        
        log.info("获取商品详情成功: {}", product.getProductName());
        return product;
    }
    
    @Override
    @Transactional
    public Product createProduct(Product product) {
        log.info("创建商品: {}", product.getProductName());
        
        product.setStatus(0); // 默认下架
        product.setSalesCount(0L);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        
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
            throw new RuntimeException("商品不存在");
        }
        
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("更新商品成功: id={}", product.getId());
        return product;
    }
    
    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        log.info("删除商品: id={}", productId);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        productRepository.deleteById(productId);
        
        log.info("删除商品成功: id={}", productId);
    }
    
    @Override
    public boolean checkStock(Long productId, Integer quantity) {
        log.info("检查库存: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            return false;
        }
        
        // 检查商品是否上架
        if (product.getStatus() != 1) {
            return false;
        }
        
        // 检查库存是否充足
        boolean hasStock = product.getStock() >= quantity;
        
        log.info("检查库存结果: productId={}, hasStock={}", productId, hasStock);
        return hasStock;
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
