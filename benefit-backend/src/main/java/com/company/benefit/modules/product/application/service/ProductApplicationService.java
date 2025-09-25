package com.company.benefit.modules.product.application.service;

import com.company.benefit.modules.product.domain.entity.Product;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import com.company.benefit.modules.product.infrastructure.controller.ProductController;
import com.company.benefit.modules.product.application.dto.*;

import java.util.List;

/**
 * 商品应用服务
 */
public interface ProductApplicationService {
    
    /**
     * 获取商品列表
     */
    List<Product> getProductList(ProductController.ProductQueryRequest request);
    
    /**
     * 根据ID获取商品
     */
    Product getProductById(Long id);
    
    /**
     * 创建商品
     */
    Product createProduct(Product product);
    
    /**
     * 更新商品
     */
    Product updateProduct(Product product);
    
    /**
     * 删除商品
     */
    void deleteProduct(Long id);
    
    /**
     * 上架商品
     */
    void putOnSale(Long id);
    
    /**
     * 下架商品
     */
    void takeOffSale(Long id);
    
    /**
     * 获取分类列表
     */
    List<ProductCategory> getCategoryList();
    
    /**
     * 创建分类
     */
    ProductCategory createCategory(ProductCategory category);
    
    /**
     * 更新分类
     */
    ProductCategory updateCategory(ProductCategory category);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
    
    /**
     * 减少库存
     */
    void reduceStock(Long productId, Integer quantity);
    
    /**
     * 增加库存
     */
    void increaseStock(Long productId, Integer quantity);
    
    // ========== 商城端专用方法 ==========
    
    /**
     * 获取商品列表 - 商城端专用
     */
    List<Product> getProductListForMall(MallProductQueryRequest request);
    
    /**
     * 获取商品详情 - 商城端专用
     */
    Product getProductDetailForMall(Long productId);
    
    /**
     * 搜索商品 - 商城端专用
     */
    List<Product> searchProductsForMall(MallProductSearchRequest request);
    
    /**
     * 获取推荐商品 - 商城端专用
     */
    List<Product> getRecommendProductsForMall(MallRecommendRequest request);
    
    /**
     * 获取分类列表 - 商城端专用
     */
    List<ProductCategory> getCategoryListForMall();
    
    /**
     * 检查库存 - 商城端专用
     */
    boolean checkStockForMall(Long productId, Integer quantity);
    
    // ========== 管理端专用方法 ==========
    
    /**
     * 获取商品列表 - 管理端专用
     */
    AdminProductListResponse getProductListForAdmin(AdminProductQueryRequest request);
    
    /**
     * 获取商品详情 - 管理端专用
     */
    Product getProductDetailForAdmin(Long productId);
    
    /**
     * 创建商品 - 管理端专用
     */
    Product createProductForAdmin(AdminProductCreateRequest request);
    
    /**
     * 更新商品 - 管理端专用
     */
    Product updateProductForAdmin(AdminProductUpdateRequest request);
    
    /**
     * 删除商品 - 管理端专用
     */
    void deleteProductForAdmin(List<Long> productIds);
    
    /**
     * 批量上架商品 - 管理端专用
     */
    void batchPutOnSaleForAdmin(List<Long> productIds);
    
    /**
     * 批量下架商品 - 管理端专用
     */
    void batchTakeOffSaleForAdmin(List<Long> productIds);
    
    /**
     * 批量调整库存 - 管理端专用
     */
    void batchAdjustStockForAdmin(AdminProductStockRequest request);
    
    /**
     * 获取商品统计信息 - 管理端专用
     */
    AdminProductStatsResponse getProductStatsForAdmin(AdminProductStatsRequest request);
    
    // ========== 内部服务专用方法 ==========
    
    /**
     * 检查商品是否存在 - 内部服务专用
     */
    boolean checkProductExists(Long productId);
    
    /**
     * 检查库存 - 内部服务专用
     */
    boolean checkStockForInternal(Long productId, Integer quantity);
    
    /**
     * 减少库存 - 内部服务专用
     */
    void reduceStockForInternal(Long productId, Integer quantity);
    
    /**
     * 增加库存 - 内部服务专用
     */
    void increaseStockForInternal(Long productId, Integer quantity);
    
    /**
     * 获取商品基本信息 - 内部服务专用
     */
    InternalProductInfoResponse getProductInfoForInternal(Long productId);
    
    /**
     * 批量获取商品信息 - 内部服务专用
     */
    List<InternalProductInfoResponse> getBatchProductInfoForInternal(List<Long> productIds);
    
    /**
     * 更新商品销量 - 内部服务专用
     */
    void updateProductSalesForInternal(Long productId, Integer quantity);
}
