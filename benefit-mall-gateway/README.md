# Benefit Mall Gateway

商城网关服务 - 为前端商城提供高性能的统一接口

## 项目介绍

这是一个独立的商城网关服务模块，专门为 `benefit-frontend` 商城提供高性能的统一接口。该模块具有以下特点：

- **高性能**: 使用缓存机制提升响应速度
- **统一接口**: 为前端提供标准化的API接口
- **独立部署**: 可以独立运行和部署
- **可扩展**: 支持水平扩展和负载均衡

## 技术栈

- Spring Boot 2.7.18
- Spring WebFlux (异步非阻塞)
- Redis (缓存)
- MyBatis Plus (数据访问)
- Lombok (代码简化)
- Jackson (JSON序列化)

## 快速开始

### 1. 环境要求

- JDK 8+
- Maven 3.6+
- Redis 6.0+
- MySQL 8.0+

### 2. 配置数据库

确保 MySQL 数据库 `benefit_enterprise` 已创建并配置正确。

### 3. 配置Redis

确保 Redis 服务正在运行。

### 4. 启动服务

```bash
# 编译项目
mvn clean compile

# 启动服务
mvn spring-boot:run
```

服务将在 `http://localhost:8081` 启动。

## API接口

### 商品相关

- `POST /api/mall/products/list` - 获取商品列表
- `POST /api/mall/products/detail` - 获取商品详情
- `POST /api/mall/products/search` - 搜索商品
- `POST /api/mall/products/recommend` - 获取推荐商品
- `POST /api/mall/products/hot` - 获取热门商品

### 分类相关

- `POST /api/mall/categories/list` - 获取分类列表
- `POST /api/mall/categories/tree` - 获取分类树

### 用户相关

- `POST /api/mall/cart/info` - 获取购物车信息
- `POST /api/mall/user/addresses` - 获取用户地址
- `POST /api/mall/orders/list` - 获取用户订单

### 健康检查

- `GET /api/mall/health` - 服务健康检查

## 性能优化

### 缓存策略

- 商品列表: 10分钟缓存
- 商品详情: 30分钟缓存
- 分类信息: 1小时缓存
- 推荐商品: 5分钟缓存

### 异步处理

使用 Spring WebFlux 实现异步非阻塞处理，提升并发性能。

## 部署说明

### 独立部署

```bash
# 打包
mvn clean package

# 运行
java -jar target/benefit-mall-gateway-1.0.0.jar
```

### Docker部署

```dockerfile
FROM openjdk:8-jre-alpine
COPY target/benefit-mall-gateway-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 监控和日志

- 健康检查: `http://localhost:8081/mall-gateway/actuator/health`
- 指标监控: `http://localhost:8081/mall-gateway/actuator/metrics`
- 日志级别: DEBUG (开发环境)

## 注意事项

1. 确保后端服务 `benefit-backend` 正在运行
2. 配置正确的数据库连接信息
3. 确保Redis服务可用
4. 生产环境请调整缓存策略和超时设置
