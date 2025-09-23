# 日志配置说明

## 概述

本项目使用SLF4J + Logback作为日志框架，提供了完整的日志记录功能。

## 日志依赖

- `spring-boot-starter-logging`: Spring Boot日志启动器
- `slf4j-api`: 日志门面
- `logback-classic`: Logback日志实现
- `logback-core`: Logback核心
- `logstash-logback-encoder`: JSON格式日志编码器
- `disruptor`: 异步日志支持

## 配置文件

### logback-spring.xml

主要的日志配置文件，包含以下功能：

1. **控制台输出**: 开发环境下的控制台日志
2. **文件输出**: 所有日志写入文件
3. **错误日志**: 单独的错误日志文件
4. **异步输出**: 使用异步Appender提高性能
5. **JSON格式**: 支持ELK等日志分析系统
6. **日志轮转**: 按时间和大小进行日志轮转

### application.yml

日志级别和基本配置：

```yaml
logging:
  level:
    root: INFO
    com.company.benefit: DEBUG
    org.springframework.security: DEBUG
    com.baomidou.mybatisplus: DEBUG
```

## 日志级别

- **ERROR**: 错误信息，需要立即处理
- **WARN**: 警告信息，可能的问题
- **INFO**: 一般信息，重要的业务流程
- **DEBUG**: 调试信息，详细的执行过程

## 日志文件

日志文件存储在 `./logs/` 目录下：

- `benefit-backend.log`: 所有日志
- `benefit-backend-error.log`: 错误日志
- `benefit-backend.json`: JSON格式日志

## 日志轮转策略

- 单个文件最大100MB
- 保留30天的历史日志
- 总大小限制3GB
- 按日期和序号命名

## 使用方式

### 1. 在类中使用日志

```java
@Slf4j
@Service
public class UserService {
    
    public void createUser(User user) {
        log.info("创建用户开始: {}", user.getUsername());
        
        try {
            // 业务逻辑
            log.debug("用户创建成功: {}", user.getUsername());
        } catch (Exception e) {
            log.error("用户创建失败: {}", user.getUsername(), e);
            throw e;
        }
    }
}
```

### 2. 使用日志工具类

```java
import com.company.benefit.util.LogUtil;

// 记录API请求
LogUtil.logApiStart("createUser", user);

// 记录业务操作
LogUtil.logBusinessOperation("创建用户", "admin", user.getUsername());

// 记录性能监控
long startTime = System.currentTimeMillis();
// ... 业务逻辑
LogUtil.logPerformance("createUser", startTime);
```

### 3. 自动日志记录

通过AOP切面自动记录所有Controller方法的请求和响应：

```java
@RestController
public class UserController {
    
    @PostMapping("/users")
    public ApiResponse<User> createUser(@RequestBody User user) {
        // 自动记录请求开始、参数、响应、耗时等信息
        return userService.createUser(user);
    }
}
```

## 环境配置

### 开发环境 (dev/default)

- 控制台输出: 开启
- 日志级别: DEBUG
- 文件输出: 开启

### 生产环境 (prod)

- 控制台输出: 关闭
- 日志级别: INFO/WARN
- 文件输出: 开启
- JSON格式: 开启

### 测试环境 (test)

- 控制台输出: 开启
- 日志级别: DEBUG
- 文件输出: 开启

## 性能优化

1. **异步日志**: 使用AsyncAppender避免阻塞主线程
2. **日志轮转**: 避免单个文件过大
3. **级别控制**: 生产环境使用合适的日志级别
4. **MDC**: 使用MDC记录请求ID，便于追踪

## 监控和告警

可以通过以下方式监控日志：

1. **文件监控**: 监控错误日志文件
2. **ELK Stack**: 使用Elasticsearch + Logstash + Kibana
3. **Prometheus**: 集成Prometheus监控
4. **自定义告警**: 基于日志内容设置告警规则

## 最佳实践

1. **合理使用日志级别**: 不要滥用DEBUG级别
2. **避免敏感信息**: 不要在日志中记录密码等敏感信息
3. **结构化日志**: 使用统一的日志格式
4. **性能考虑**: 避免在循环中记录大量日志
5. **异常处理**: 记录完整的异常堆栈信息
