package com.company.benefit.modules.product.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.benefit.modules.product.application.dto.ProductCreateRequest;
import com.company.benefit.modules.product.application.dto.ProductQueryRequest;
import com.company.benefit.modules.product.application.dto.*;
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

import java.math.BigDecimal;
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
    public List<Product> getProductList(ProductQueryRequest request) {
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
    
    // ========== 商城端专用方法实现 ==========
    
    @Override
    public List<Product> getProductListForMall(MallProductQueryRequest request) {
        log.info("商城端获取商品列表: {}", request);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 只显示上架的商品
        queryWrapper.eq("status", 1);
        
        // 只显示有库存的商品
        if (request.getInStockOnly() != null && request.getInStockOnly()) {
            queryWrapper.gt("stock", 0);
        }
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq("category_id", request.getCategoryId());
        }
        
        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            queryWrapper.like("product_name", request.getKeyword())
                       .or()
                       .like("description", request.getKeyword());
        }
        
        // 价格范围筛选
        if (request.getMinPrice() != null) {
            queryWrapper.ge("price", request.getMinPrice());
        }
        if (request.getMaxPrice() != null) {
            queryWrapper.le("price", request.getMaxPrice());
        }
        
        // 排序
        if (StringUtils.hasText(request.getSortBy())) {
            switch (request.getSortBy()) {
                case "price_asc":
                    queryWrapper.orderByAsc("price");
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc("price");
                    break;
                case "sales_desc":
                    queryWrapper.orderByDesc("sales_count");
                    break;
                default:
                    queryWrapper.orderByDesc("created_at");
                    break;
            }
        } else {
            queryWrapper.orderByDesc("created_at");
        }
        
        // 分页
        Page<Product> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Product> result = productRepository.selectPage(page, queryWrapper);
        
        log.info("商城端获取商品列表成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public Product getProductDetailForMall(Long productId) {
        log.info("商城端获取商品详情: productId={}", productId);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        // 只返回上架的商品
        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        
        log.info("商城端获取商品详情成功: {}", product.getProductName());
        return product;
    }
    
    @Override
    public List<Product> searchProductsForMall(MallProductSearchRequest request) {
        log.info("商城端搜索商品: {}", request);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 只显示上架的商品
        queryWrapper.eq("status", 1);
        
        // 只显示有库存的商品
        if (request.getInStockOnly() != null && request.getInStockOnly()) {
            queryWrapper.gt("stock", 0);
        }
        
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
        
        // 价格范围筛选
        if (request.getMinPrice() != null) {
            queryWrapper.ge("price", request.getMinPrice());
        }
        if (request.getMaxPrice() != null) {
            queryWrapper.le("price", request.getMaxPrice());
        }
        
        // 排序
        if (StringUtils.hasText(request.getSortBy())) {
            switch (request.getSortBy()) {
                case "price_asc":
                    queryWrapper.orderByAsc("price");
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc("price");
                    break;
                case "sales_desc":
                    queryWrapper.orderByDesc("sales_count");
                    break;
                default:
                    queryWrapper.orderByDesc("created_at");
                    break;
            }
        } else {
            queryWrapper.orderByDesc("created_at");
        }
        
        // 分页
        Page<Product> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Product> result = productRepository.selectPage(page, queryWrapper);
        
        log.info("商城端搜索商品成功，共{}条记录", result.getTotal());
        return result.getRecords();
    }
    
    @Override
    public List<Product> getRecommendProductsForMall(MallRecommendRequest request) {
        log.info("商城端获取推荐商品: {}", request);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 只显示上架的商品
        queryWrapper.eq("status", 1);
        
        // 只显示有库存的商品
        queryWrapper.gt("stock", 0);
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq("category_id", request.getCategoryId());
        }
        
        // 根据推荐类型排序
        switch (request.getRecommendType()) {
            case "hot":
                queryWrapper.orderByDesc("sales_count");
                break;
            case "new":
                queryWrapper.orderByDesc("created_at");
                break;
            case "similar":
                // 这里可以根据用户历史行为推荐相似商品
                queryWrapper.orderByDesc("sales_count");
                break;
            case "personal":
                // 这里可以根据用户个性化推荐
                queryWrapper.orderByDesc("sales_count");
                break;
            default:
                queryWrapper.orderByDesc("sales_count");
                break;
        }
        
        // 限制数量
        queryWrapper.last("LIMIT " + request.getLimit());
        
        List<Product> products = productRepository.selectList(queryWrapper);
        
        log.info("商城端获取推荐商品成功，共{}条记录", products.size());
        return products;
    }
    
    @Override
    public List<ProductCategory> getCategoryListForMall() {
        log.info("商城端获取分类列表");
        
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order")
                   .orderByAsc("id");
        
        List<ProductCategory> categories = productCategoryRepository.selectList(queryWrapper);
        
        log.info("商城端获取分类列表成功，共{}个分类", categories.size());
        return categories;
    }
    
    @Override
    public boolean checkStockForMall(Long productId, Integer quantity) {
        log.info("商城端检查库存: productId={}, quantity={}", productId, quantity);
        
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
        
        log.info("商城端检查库存结果: productId={}, hasStock={}", productId, hasStock);
        return hasStock;
    }
    
    // ========== 管理端专用方法实现 ==========
    
    @Override
    public AdminProductListResponse getProductListForAdmin(AdminProductQueryRequest request) {
        log.info("管理端获取商品列表: {}", request);
        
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
        
        // 价格范围筛选
        if (request.getMinPrice() != null) {
            queryWrapper.ge("price", request.getMinPrice());
        }
        if (request.getMaxPrice() != null) {
            queryWrapper.le("price", request.getMaxPrice());
        }
        
        // 库存范围筛选
        if (request.getMinStock() != null) {
            queryWrapper.ge("stock", request.getMinStock());
        }
        if (request.getMaxStock() != null) {
            queryWrapper.le("stock", request.getMaxStock());
        }
        
        // 时间范围筛选
        if (StringUtils.hasText(request.getStartTime())) {
            queryWrapper.ge("created_at", request.getStartTime());
        }
        if (StringUtils.hasText(request.getEndTime())) {
            queryWrapper.le("created_at", request.getEndTime());
        }
        
        // 排序
        if (StringUtils.hasText(request.getSortBy())) {
            switch (request.getSortBy()) {
                case "price_asc":
                    queryWrapper.orderByAsc("price");
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc("price");
                    break;
                case "stock_asc":
                    queryWrapper.orderByAsc("stock");
                    break;
                case "stock_desc":
                    queryWrapper.orderByDesc("stock");
                    break;
                case "sales_asc":
                    queryWrapper.orderByAsc("sales_count");
                    break;
                case "sales_desc":
                    queryWrapper.orderByDesc("sales_count");
                    break;
                case "create_time_asc":
                    queryWrapper.orderByAsc("created_at");
                    break;
                case "create_time_desc":
                    queryWrapper.orderByDesc("created_at");
                    break;
                default:
                    queryWrapper.orderByDesc("created_at");
                    break;
            }
        } else {
            queryWrapper.orderByDesc("created_at");
        }
        
        // 分页
        Page<Product> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Product> result = productRepository.selectPage(page, queryWrapper);
        
        // 构建响应
        AdminProductListResponse response = new AdminProductListResponse();
        response.setProducts(result.getRecords());
        response.setTotal(result.getTotal());
        response.setPageNum(request.getPageNum());
        response.setPageSize(request.getPageSize());
        response.setTotalPages((int) Math.ceil((double) result.getTotal() / request.getPageSize()));
        response.setHasNext(result.hasNext());
        response.setHasPrev(result.hasPrevious());
        
        log.info("管理端获取商品列表成功，共{}条记录", result.getTotal());
        return response;
    }
    
    @Override
    public Product getProductDetailForAdmin(Long productId) {
        log.info("管理端获取商品详情: productId={}", productId);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        log.info("管理端获取商品详情成功: {}", product.getProductName());
        return product;
    }
    
    @Override
    @Transactional
    public Product createProductForAdmin(AdminProductCreateRequest request) {
        log.info("管理端创建商品: {}", request.getProductName());
        
        // 验证分类是否存在
        ProductCategory category = productCategoryRepository.selectById(request.getCategoryId());
        if (category == null) {
            throw new RuntimeException("商品分类不存在");
        }
        
        // 创建商品实体
        Product product = new Product();
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(BigDecimal.valueOf(request.getPrice()));
        product.setStock(request.getStock());
        product.setCategoryId(request.getCategoryId());
        product.setImageUrl(request.getImageUrl());
        product.setStatus(request.getStatus());
        product.setSortOrder(request.getSortOrder());
        product.setTags(request.getTags());
        product.setSpecifications(request.getSpecifications());
        product.setWeight(request.getWeight());
        product.setVolume(request.getVolume());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        
        // 业务规则验证
        if (!productDomainService.validateProduct(product)) {
            throw new RuntimeException("商品信息不符合业务规则");
        }
        
        // 保存商品
        productRepository.insert(product);
        
        log.info("管理端创建商品成功: id={}, name={}", product.getId(), product.getProductName());
        return product;
    }
    
    @Override
    @Transactional
    public Product updateProductForAdmin(AdminProductUpdateRequest request) {
        log.info("管理端更新商品: productId={}, name={}", request.getProductId(), request.getProductName());
        
        // 检查商品是否存在
        Product existingProduct = productRepository.selectById(request.getProductId());
        if (existingProduct == null) {
            throw new ProductNotFoundException(request.getProductId());
        }
        
        // 验证分类是否存在
        ProductCategory category = productCategoryRepository.selectById(request.getCategoryId());
        if (category == null) {
            throw new RuntimeException("商品分类不存在");
        }
        
        // 更新商品信息
        existingProduct.setProductName(request.getProductName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(BigDecimal.valueOf(request.getPrice()));
        existingProduct.setStock(request.getStock());
        existingProduct.setCategoryId(request.getCategoryId());
        existingProduct.setImageUrl(request.getImageUrl());
        if (request.getStatus() != null) {
            existingProduct.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            existingProduct.setSortOrder(request.getSortOrder());
        }
        existingProduct.setTags(request.getTags());
        existingProduct.setSpecifications(request.getSpecifications());
        existingProduct.setWeight(request.getWeight());
        existingProduct.setVolume(request.getVolume());
        existingProduct.setUpdatedAt(LocalDateTime.now());
        
        // 业务规则验证
        if (!productDomainService.validateProduct(existingProduct)) {
            throw new RuntimeException("商品信息不符合业务规则");
        }
        
        // 更新商品
        productRepository.updateById(existingProduct);
        
        log.info("管理端更新商品成功: id={}", existingProduct.getId());
        return existingProduct;
    }
    
    @Override
    @Transactional
    public void deleteProductForAdmin(List<Long> productIds) {
        log.info("管理端删除商品: productIds={}", productIds);
        
        for (Long productId : productIds) {
            Product product = productRepository.selectById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId);
            }
            
            // 检查是否可以删除
            if (!productDomainService.canDeleteProduct(product)) {
                throw new RuntimeException("商品正在使用中，无法删除: " + product.getProductName());
            }
            
            productRepository.deleteById(productId);
        }
        
        log.info("管理端删除商品成功: productIds={}", productIds);
    }
    
    @Override
    @Transactional
    public void batchPutOnSaleForAdmin(List<Long> productIds) {
        log.info("管理端批量上架商品: productIds={}", productIds);
        
        for (Long productId : productIds) {
            Product product = productRepository.selectById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId);
            }
            
            // 检查是否可以上架
            if (!productDomainService.canPutOnSale(product)) {
                throw new RuntimeException("商品不符合上架条件: " + product.getProductName());
            }
            
            product.setStatus(1);
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.updateById(product);
        }
        
        log.info("管理端批量上架商品成功: productIds={}", productIds);
    }
    
    @Override
    @Transactional
    public void batchTakeOffSaleForAdmin(List<Long> productIds) {
        log.info("管理端批量下架商品: productIds={}", productIds);
        
        for (Long productId : productIds) {
            Product product = productRepository.selectById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId);
            }
            
            product.setStatus(0);
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.updateById(product);
        }
        
        log.info("管理端批量下架商品成功: productIds={}", productIds);
    }
    
    @Override
    @Transactional
    public void batchAdjustStockForAdmin(AdminProductStockRequest request) {
        log.info("管理端批量调整库存: productIds={}, operation={}, quantity={}", 
                request.getProductIds(), request.getOperation(), request.getQuantity());
        
        for (Long productId : request.getProductIds()) {
            Product product = productRepository.selectById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId);
            }
            
            switch (request.getOperation()) {
                case "increase":
                    product.setStock(product.getStock() + request.getQuantity());
                    break;
                case "decrease":
                    if (product.getStock() < request.getQuantity()) {
                        throw new RuntimeException("库存不足: " + product.getProductName());
                    }
                    product.setStock(product.getStock() - request.getQuantity());
                    break;
                case "set":
                    product.setStock(request.getQuantity());
                    break;
                default:
                    throw new RuntimeException("不支持的操作类型: " + request.getOperation());
            }
            
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.updateById(product);
        }
        
        log.info("管理端批量调整库存成功: productIds={}", request.getProductIds());
    }
    
    @Override
    public AdminProductStatsResponse getProductStatsForAdmin(AdminProductStatsRequest request) {
        log.info("管理端获取商品统计信息: {}", request);
        
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        // 时间范围筛选
        if (StringUtils.hasText(request.getStartTime())) {
            queryWrapper.ge("created_at", request.getStartTime());
        }
        if (StringUtils.hasText(request.getEndTime())) {
            queryWrapper.le("created_at", request.getEndTime());
        }
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq("category_id", request.getCategoryId());
        }
        
        // 状态筛选
        if (request.getStatus() != null) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        List<Product> products = productRepository.selectList(queryWrapper);
        
        // 计算统计信息
        AdminProductStatsResponse response = new AdminProductStatsResponse();
        response.setTotalProducts((long) products.size());
        
        long onSaleCount = products.stream().mapToLong(p -> p.getStatus() == 1 ? 1 : 0).sum();
        response.setOnSaleProducts(onSaleCount);
        response.setOffSaleProducts((long) products.size() - onSaleCount);
        
        long lowStockCount = products.stream().mapToLong(p -> p.getStock() < 10 ? 1 : 0).sum();
        response.setLowStockProducts(lowStockCount);
        
        long totalStock = products.stream().mapToLong(Product::getStock).sum();
        response.setTotalStock(totalStock);
        
        double totalValue = products.stream().mapToDouble(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())).doubleValue()).sum();
        response.setTotalValue(totalValue);
        
        if (!products.isEmpty()) {
            double averagePrice = products.stream().mapToDouble(p -> p.getPrice().doubleValue()).average().orElse(0.0);
            response.setAveragePrice(averagePrice);
            
            double maxPrice = products.stream().mapToDouble(p -> p.getPrice().doubleValue()).max().orElse(0.0);
            response.setMaxPrice(maxPrice);
            
            double minPrice = products.stream().mapToDouble(p -> p.getPrice().doubleValue()).min().orElse(0.0);
            response.setMinPrice(minPrice);
            
            long totalSales = products.stream().mapToLong(Product::getSalesCount).sum();
            response.setTotalSales(totalSales);
            
            double averageSales = products.stream().mapToLong(Product::getSalesCount).average().orElse(0.0);
            response.setAverageSales(averageSales);
        }
        
        log.info("管理端获取商品统计信息成功");
        return response;
    }
    
    // ========== 内部服务专用方法实现 ==========
    
    @Override
    public boolean checkProductExists(Long productId) {
        log.info("内部服务检查商品是否存在: productId={}", productId);
        
        Product product = productRepository.selectById(productId);
        boolean exists = product != null;
        
        log.info("内部服务检查商品是否存在结果: productId={}, exists={}", productId, exists);
        return exists;
    }
    
    @Override
    public boolean checkStockForInternal(Long productId, Integer quantity) {
        log.info("内部服务检查库存: productId={}, quantity={}", productId, quantity);
        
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
        
        log.info("内部服务检查库存结果: productId={}, hasStock={}", productId, hasStock);
        return hasStock;
    }
    
    @Override
    @Transactional
    public void reduceStockForInternal(Long productId, Integer quantity) {
        log.info("内部服务减少库存: productId={}, quantity={}", productId, quantity);
        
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
        
        log.info("内部服务减少库存成功: productId={}, quantity={}", productId, quantity);
    }
    
    @Override
    @Transactional
    public void increaseStockForInternal(Long productId, Integer quantity) {
        log.info("内部服务增加库存: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        product.setStock(product.getStock() + quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("内部服务增加库存成功: productId={}, quantity={}", productId, quantity);
    }
    
    @Override
    public InternalProductInfoResponse getProductInfoForInternal(Long productId) {
        log.info("内部服务获取商品信息: productId={}", productId);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        InternalProductInfoResponse response = new InternalProductInfoResponse();
        response.setProductId(product.getId());
        response.setProductName(product.getProductName());
        response.setPrice(product.getPrice().doubleValue());
        response.setStock(product.getStock());
        response.setStatus(product.getStatus());
        response.setCategoryId(product.getCategoryId());
        response.setImageUrl(product.getImageUrl());
        response.setDescription(product.getDescription());
        
        log.info("内部服务获取商品信息成功: productId={}", productId);
        return response;
    }
    
    @Override
    public List<InternalProductInfoResponse> getBatchProductInfoForInternal(List<Long> productIds) {
        log.info("内部服务批量获取商品信息: productIds={}", productIds);
        
        List<Product> products = productRepository.selectBatchIds(productIds);
        
        List<InternalProductInfoResponse> responses = products.stream()
                .map(product -> {
                    InternalProductInfoResponse response = new InternalProductInfoResponse();
                    response.setProductId(product.getId());
                    response.setProductName(product.getProductName());
                    response.setPrice(product.getPrice().doubleValue());
                    response.setStock(product.getStock());
                    response.setStatus(product.getStatus());
                    response.setCategoryId(product.getCategoryId());
                    response.setImageUrl(product.getImageUrl());
                    response.setDescription(product.getDescription());
                    return response;
                })
                .collect(java.util.stream.Collectors.toList());
        
        log.info("内部服务批量获取商品信息成功: productIds={}, count={}", productIds, responses.size());
        return responses;
    }
    
    @Override
    @Transactional
    public void updateProductSalesForInternal(Long productId, Integer quantity) {
        log.info("内部服务更新商品销量: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        product.setSalesCount(product.getSalesCount() + quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.updateById(product);
        
        log.info("内部服务更新商品销量成功: productId={}, quantity={}", productId, quantity);
    }
}
