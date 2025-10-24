package com.company.benefit.shared.config;

import io.minio.MinioClient;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 配置类
 * 从环境变量中读取 MinIO 连接配置
 */
@Configuration
@Getter
public class MinioConfig {

    /**
     * MinIO 服务器地址
     */
    @Value("${minio.endpoint:localhost}")
    private String endpoint;

    /**
     * MinIO 服务器端口
     */
    @Value("${minio.port:9000}")
    private Integer port;

    /**
     * MinIO 访问密钥
     */
    @Value("${minio.access-key:minioadmin}")
    private String accessKey;

    /**
     * MinIO 秘密密钥
     */
    @Value("${minio.secret-key:minioadmin}")
    private String secretKey;

    /**
     * 是否使用 HTTPS
     */
    @Value("${minio.secure:false}")
    private Boolean secure;

    /**
     * 默认存储桶名称
     */
    @Value("${minio.bucket-name:benefit-files}")
    private String bucketName;

    /**
     * 创建 MinIO 客户端 Bean
     */
    @Bean
    public MinioClient minioClient() {
        String url = (secure ? "https://" : "http://") + endpoint + ":" + port;
        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }

    /**
     * 获取完整的 MinIO 服务器地址
     */
    public String getServerUrl() {
        return (secure ? "https://" : "http://") + endpoint + ":" + port;
    }
}
