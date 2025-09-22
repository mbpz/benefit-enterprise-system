package com.company.benefit.service;

import com.company.benefit.model.Product;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts();
    
    Product getProductById(Long id);
    
    Product createProduct(Product product);
    
    Product updateProduct(Product product);
    
    void deleteProduct(Long id);
    
    List<Product> getProductsByCategory(Long categoryId);
    
    // 添加缺失的方法
    Product getProductDetail(Long productId);
    List<Product> getProductList(Long categoryId, String keyword, Integer status);
    void toggleProductStatus(Long productId, Integer status);
    Product updateProduct(Long productId, Product product); // 重载方法
    void batchUpdateStock(List<Long> productIds, List<Integer> quantities); // 批量更新库存
}
