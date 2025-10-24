package com.company.benefit.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * 测试 MinIO 配置类
 * 用于加载测试环境的 MinIO 配置
 */
@Configuration
@PropertySource("classpath:minio-env.properties")
public class TestMinioConfig {
    // 这个类用于加载测试配置文件
}
