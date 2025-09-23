package com.company.benefit.aspect;

import com.company.benefit.util.LogUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * 日志切面
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 定义切点：所有Controller类的方法
     */
    @Pointcut("execution(* com.company.benefit.controller.*.*(..))")
    public void controllerPointcut() {}

    /**
     * 环绕通知：记录API请求和响应
     */
    @Around("controllerPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 设置请求ID
        LogUtil.setRequestId();
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
            
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            String apiName = className + "." + methodName;
            
            // 记录请求开始
            if (request != null) {
                log.info("API请求开始: {} - URL: {} - Method: {} - IP: {} - 参数: {}", 
                    apiName, request.getRequestURL(), request.getMethod(), 
                    getClientIpAddress(request), Arrays.toString(joinPoint.getArgs()));
            } else {
                log.info("API请求开始: {} - 参数: {}", apiName, Arrays.toString(joinPoint.getArgs()));
            }
            
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            // 记录请求结束
            long duration = System.currentTimeMillis() - startTime;
            log.info("API请求结束: {} - 耗时: {}ms - 结果: {}", apiName, duration, 
                result != null ? result.toString() : "null");
            
            // 性能监控
            LogUtil.logPerformance(apiName, startTime);
            
            return result;
            
        } catch (Exception e) {
            // 记录异常
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            String apiName = className + "." + methodName;
            
            LogUtil.logApiError(apiName, e);
            throw e;
            
        } finally {
            // 清除请求ID
            LogUtil.clearRequestId();
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
