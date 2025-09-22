package com.company.benefit.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }
    
    /**
     * 设置缓存并指定过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    /**
     * 获取缓存
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }
    
    /**
     * 判断缓存是否存在
     */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * 设置过期时间
     */
    public void expire(String key, long timeout, TimeUnit unit) {
        redisTemplate.expire(key, timeout, unit);
    }
    
    /**
     * 删除缓存（别名方法）
     */
    public void del(String key) {
        delete(key);
    }
    
    /**
     * 设置缓存并指定过期时间（秒）
     */
    public void set(String key, Object value, int seconds) {
        set(key, value, seconds, TimeUnit.SECONDS);
    }
    
    /**
     * 获取缓存并指定类型
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object obj = get(key);
        if (obj != null && clazz.isInstance(obj)) {
            return (T) obj;
        }
        return null;
    }
    
    /**
     * 分布式锁
     */
    public boolean tryLock(String key, int waitTime, int leaseTime) {
        // 简单的Redis锁实现
        String lockKey = "lock:" + key;
        Boolean success = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", leaseTime, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }
    
    /**
     * 释放锁
     */
    public void unlock(String key) {
        String lockKey = "lock:" + key;
        delete(lockKey);
    }
    
    /**
     * 集合操作 - 添加元素
     */
    public void sSet(String key, Object... values) {
        redisTemplate.opsForSet().add(key, values);
    }
    
    /**
     * 设置过期时间（秒）
     */
    public void expire(String key, int seconds) {
        expire(key, seconds, TimeUnit.SECONDS);
    }
    
    /**
     * 获取匹配的键
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }
}
