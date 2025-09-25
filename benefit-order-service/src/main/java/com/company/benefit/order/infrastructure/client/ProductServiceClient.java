import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
package com.company.benefit.order.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 商品服务客户端
 */
@FeignClient(name = "benefit-product-service", url = "http://localhost:8082")
public interface ProductServiceClient {
    
    /**
     * 获取商品信息
     */
    @GetMapping("/api/products/{productId}")
    Object getProductById(@PathVariable("productId") Long productId);
    
    /**
     * 检查库存
     */
    @PostMapping("/api/products/{productId}/stock/check")
    Boolean checkStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);
}
