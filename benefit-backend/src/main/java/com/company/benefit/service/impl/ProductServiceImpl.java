package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.Product;
import com.company.benefit.repository.ProductRepository;
import com.company.benefit.service.ProductService;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 商品服务实现（完善版 - 防超卖）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final RedisUtil redisUtil;

    @Override
    public Product updateProduct(Long productId, Product product) {
        product.setId(productId);
        return updateProduct(product);
    }

    /**
     * 更新库存（带分布式锁防超卖）
     */
    @Transactional
    public void updateStock(Long id, Integer quantity) {
        // 1. 获取分布式锁
        String lockKey = "product:stock:lock:" + id;
        boolean locked = redisUtil.tryLock(lockKey, 3000, 5000); // 尝试获取锁，最多等待3秒，锁超时5秒
        
        if (!locked) {
            log.error("获取商品库存锁失败，商品ID: {}", id);
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            // 2. 双重校验库存
            Product product = productRepository.selectById(id);
            if (product == null) {
                throw new BusinessException("商品不存在");
            }
            
            if (product.getStock() < quantity) {
                log.error("商品库存不足，商品ID: {}, 当前库存: {}, 请求数量: {}", id, product.getStock(), quantity);
                throw new BusinessException("商品库存不足");
            }
            
            // 3. 更新库存
            product.setStock(product.getStock() - quantity);
            productRepository.updateById(product);
            
            // 4. 更新缓存
            redisUtil.set("product:info:" + id, product, 3600);
            
            log.info("商品库存更新成功，商品ID: {}, 减少数量: {}, 剩余库存: {}", id, quantity, product.getStock());
            
        } finally {
            // 5. 释放锁
            redisUtil.unlock(lockKey);
        }
    }


    @Override
    public List<Product> getAllProducts() {
        return productRepository.selectList(null);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.selectById(id);
    }

    @Override
    public Product createProduct(Product product) {
        productRepository.insert(product);
        return product;
    }

    @Override
    public Product updateProduct(Product product) {
        productRepository.updateById(product);
        return product;
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id", categoryId);
        return productRepository.selectList(queryWrapper);
    }

    @Override
    public Product getProductDetail(Long productId) {
        return productRepository.selectById(productId);
    }

    @Override
    public List<Product> getProductList(Long categoryId, String keyword, Integer status) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("name", keyword);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return productRepository.selectList(queryWrapper);
    }

    @Override
    public void toggleProductStatus(Long productId, Integer status) {
        Product product = productRepository.selectById(productId);
        if (product != null) {
            product.setStatus(status);
            productRepository.updateById(product);
        }
    }

    @Override
    public void batchUpdateStock(List<Long> productIds, List<Integer> quantities) {
        if (productIds.size() != quantities.size()) {
            throw new BusinessException("商品ID与数量不匹配");
        }
        
        for (int i = 0; i < productIds.size(); i++) {
            updateStock(productIds.get(i), quantities.get(i));
        }
    }
}