package com.company.benefit.mall.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 后端服务配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "gateway.backend")
public class BackendServiceConfig {
    
    /**
     * 后端服务基础URL
     */
    private String baseUrl = "http://localhost:8080";
    
    /**
     * 连接超时时间（毫秒）
     */
    private int connectTimeout = 5000;
    
    /**
     * 读取超时时间（毫秒）
     */
    private int readTimeout = 10000;
    
    /**
     * 重试次数
     */
    private int retryCount = 3;
    
    /**
     * 重试间隔（毫秒）
     */
    private int retryInterval = 1000;
}
