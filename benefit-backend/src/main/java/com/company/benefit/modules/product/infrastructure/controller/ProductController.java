package com.company.benefit.modules.product.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.product.application.service.ProductApplicationService;
import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 商品控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductApplicationService productApplicationService;
    
    /**
     * 获取商品列表
     */
    @PostMapping("/list")
    public ApiResponse<List<Product>> getProductList(@RequestBody ProductQueryRequest request) {
        log.info("获取商品列表请求: {}", request);
        
        try {
            List<Product> products = productApplicationService.getProductList(request);
            return ApiResponse.success(products);
        } catch (Exception e) {
            log.error("获取商品列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品详情
     */
    @PostMapping("/detail")
    public ApiResponse<Product> getProductById(@RequestBody ProductDetailRequest request) {
        log.info("获取商品详情请求: id={}", request.getId());
        
        try {
            Product product = productApplicationService.getProductById(request.getId());
            if (product == null) {
                return ApiResponse.error("商品不存在");
            }
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("获取商品详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取商品详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建商品
     */
    @PostMapping
    public ApiResponse<Product> createProduct(@Valid @RequestBody Product product) {
        log.info("创建商品请求: {}", product.getProductName());
        
        try {
            Product createdProduct = productApplicationService.createProduct(product);
            return ApiResponse.success(createdProduct);
        } catch (Exception e) {
            log.error("创建商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新商品
     */
    @PostMapping("/update")
    public ApiResponse<Product> updateProduct(@Valid @RequestBody ProductUpdateRequest request) {
        log.info("更新商品请求: id={}, name={}", request.getId(), request.getProductName());
        
        try {
            Product product = new Product();
            product.setId(request.getId());
            product.setProductName(request.getProductName());
            product.setDescription(request.getDescription());
            product.setPrice(request.getPrice());
            product.setOriginalPrice(request.getOriginalPrice());
            product.setImageUrl(request.getImageUrl());
            product.setStock(request.getStock());
            product.setCategoryId(request.getCategoryId());
            product.setStatus(request.getStatus());
            
            Product updatedProduct = productApplicationService.updateProduct(product);
            return ApiResponse.success(updatedProduct);
        } catch (Exception e) {
            log.error("更新商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除商品
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteProduct(@RequestBody ProductDeleteRequest request) {
        log.info("删除商品请求: id={}", request.getId());
        
        try {
            productApplicationService.deleteProduct(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("删除商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 上架商品
     */
    @PostMapping("/on-sale")
    public ApiResponse<Void> putOnSale(@RequestBody ProductOnSaleRequest request) {
        log.info("上架商品请求: id={}", request.getId());
        
        try {
            productApplicationService.putOnSale(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("上架商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("上架商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 下架商品
     */
    @PostMapping("/off-sale")
    public ApiResponse<Void> takeOffSale(@RequestBody ProductOffSaleRequest request) {
        log.info("下架商品请求: id={}", request.getId());
        
        try {
            productApplicationService.takeOffSale(request.getId());
            return ApiResponse.success();
        } catch (Exception e) {
            log.error("下架商品失败: {}", e.getMessage(), e);
            return ApiResponse.error("下架商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类列表
     */
    @PostMapping("/categories/list")
    public ApiResponse<List<ProductCategory>> getCategoryList() {
        log.info("获取分类列表请求");
        
        try {
            List<ProductCategory> categories = productApplicationService.getCategoryList();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建分类
     */
    @PostMapping("/categories")
    public ApiResponse<ProductCategory> createCategory(@Valid @RequestBody ProductCategory category) {
        log.info("创建分类请求: {}", category.getCategoryName());
        
        try {
            ProductCategory createdCategory = productApplicationService.createCategory(category);
            return ApiResponse.success(createdCategory);
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建分类失败: " + e.getMessage());
        }
    }
    
    // 请求对象类
    public static class ProductQueryRequest {
        private String keyword;
        private Long categoryId;
        private Integer status;
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        
        // Getters and Setters
        public String getKeyword() { return keyword; }
        public void setKeyword(String keyword) { this.keyword = keyword; }
        
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        
        public Integer getPageNum() { return pageNum; }
        public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
        
        public Integer getPageSize() { return pageSize; }
        public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    }
    
    public static class ProductDetailRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ProductUpdateRequest {
        private Long id;
        private String productName;
        private String description;
        private java.math.BigDecimal price;
        private java.math.BigDecimal originalPrice;
        private String imageUrl;
        private Integer stock;
        private Long categoryId;
        private Integer status;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public java.math.BigDecimal getPrice() { return price; }
        public void setPrice(java.math.BigDecimal price) { this.price = price; }
        
        public java.math.BigDecimal getOriginalPrice() { return originalPrice; }
        public void setOriginalPrice(java.math.BigDecimal originalPrice) { this.originalPrice = originalPrice; }
        
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        
        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }
        
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }
    
    public static class ProductDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ProductOnSaleRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class ProductOffSaleRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
