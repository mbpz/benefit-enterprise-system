package com.company.benefit.util;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * 日志工具类
 */
@Slf4j
public class LogUtil {

    /**
     * 设置请求ID到MDC
     */
    public static void setRequestId() {
        String requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put("requestId", requestId);
    }

    /**
     * 清除MDC中的请求ID
     */
    public static void clearRequestId() {
        MDC.remove("requestId");
    }

    /**
     * 记录API请求开始
     */
    public static void logApiStart(String apiName, Object... params) {
        log.info("API请求开始: {} - 参数: {}", apiName, params);
    }

    /**
     * 记录API请求结束
     */
    public static void logApiEnd(String apiName, Object result) {
        log.info("API请求结束: {} - 结果: {}", apiName, result);
    }

    /**
     * 记录API请求异常
     */
    public static void logApiError(String apiName, Exception e) {
        log.error("API请求异常: {} - 错误: {}", apiName, e.getMessage(), e);
    }

    /**
     * 记录业务操作
     */
    public static void logBusinessOperation(String operation, String operator, Object... details) {
        log.info("业务操作: {} - 操作人: {} - 详情: {}", operation, operator, details);
    }

    /**
     * 记录性能监控
     */
    public static void logPerformance(String operation, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        if (duration > 1000) {
            log.warn("性能警告: {} 耗时 {}ms", operation, duration);
        } else {
            log.debug("性能监控: {} 耗时 {}ms", operation, duration);
        }
    }

    /**
     * 记录数据库操作
     */
    public static void logDatabaseOperation(String operation, String table, Object... params) {
        log.debug("数据库操作: {} - 表: {} - 参数: {}", operation, table, params);
    }

    /**
     * 记录缓存操作
     */
    public static void logCacheOperation(String operation, String key, Object value) {
        log.debug("缓存操作: {} - 键: {} - 值: {}", operation, key, value);
    }

    /**
     * 记录安全相关操作
     */
    public static void logSecurityOperation(String operation, String user, String ip) {
        log.warn("安全操作: {} - 用户: {} - IP: {}", operation, user, ip);
    }
}
