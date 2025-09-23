package com.company.benefit.modules.shared.infrastructure.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtil {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Redis设置缓存成功: key={}", key);
        } catch (Exception e) {
            log.error("Redis设置缓存失败: key={}, error={}", key, e.getMessage(), e);
        }
    }
    
    /**
     * 设置缓存并指定过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            log.debug("Redis设置缓存成功: key={}, timeout={}, unit={}", key, timeout, unit);
        } catch (Exception e) {
            log.error("Redis设置缓存失败: key={}, timeout={}, unit={}, error={}", key, timeout, unit, e.getMessage(), e);
        }
    }
    
    /**
     * 设置缓存并指定过期时间（秒）
     */
    public void set(String key, Object value, long timeout) {
        set(key, value, timeout, TimeUnit.SECONDS);
    }
    
    /**
     * 获取缓存
     */
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Redis获取缓存: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Redis获取缓存失败: key={}, error={}", key, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取缓存并指定类型
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("Redis获取缓存失败: key={}, clazz={}, error={}", key, clazz, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
            log.debug("Redis删除缓存成功: key={}", key);
        } catch (Exception e) {
            log.error("Redis删除缓存失败: key={}, error={}", key, e.getMessage(), e);
        }
    }
    
    /**
     * 检查key是否存在
     */
    public Boolean hasKey(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            log.debug("Redis检查key是否存在: key={}, exists={}", key, exists);
            return exists;
        } catch (Exception e) {
            log.error("Redis检查key是否存在失败: key={}, error={}", key, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            log.debug("Redis设置过期时间: key={}, timeout={}, unit={}, result={}", key, timeout, unit, result);
            return result;
        } catch (Exception e) {
            log.error("Redis设置过期时间失败: key={}, timeout={}, unit={}, error={}", key, timeout, unit, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 设置过期时间（秒）
     */
    public Boolean expire(String key, long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }
    
    /**
     * 获取过期时间
     */
    public Long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key);
            log.debug("Redis获取过期时间: key={}, expire={}", key, expire);
            return expire;
        } catch (Exception e) {
            log.error("Redis获取过期时间失败: key={}, error={}", key, e.getMessage(), e);
            return -1L;
        }
    }
}
