# 商城网关服务部署指南

## 快速开始

### 1. 本地开发环境

```bash
# 1. 启动后端服务
cd benefit-enterprise-system/benefit-backend
mvn spring-boot:run

# 2. 启动网关服务
cd benefit-enterprise-system/benefit-mall-gateway
mvn spring-boot:run

# 3. 测试服务
./test-gateway.sh
```

### 2. Docker部署

```bash
# 构建镜像
docker build -t benefit-mall-gateway .

# 运行容器
docker run -d \
  --name mall-gateway \
  -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e BACKEND_URL=http://host.docker.internal:8080 \
  benefit-mall-gateway
```

### 3. Docker Compose部署

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f mall-gateway
```

## 环境配置

### 开发环境

```yaml
# application.yml
server:
  port: 8081
  servlet:
    context-path: /mall-gateway

gateway:
  backend:
    base-url: http://localhost:8080
```

### 生产环境

```yaml
# application-prod.yml
gateway:
  backend:
    base-url: ${BACKEND_URL:http://backend:8080}

spring:
  redis:
    host: ${REDIS_HOST:redis}
  datasource:
    url: jdbc:mysql://${DB_HOST:mysql}:3306/${DB_NAME:benefit_enterprise}
```

## 性能优化

### 1. 连接池配置

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
  redis:
    lettuce:
      pool:
        max-active: 50
        max-idle: 20
```

### 2. 缓存策略

```yaml
cache:
  product:
    ttl: 600000    # 商品缓存10分钟
  category:
    ttl: 3600000  # 分类缓存1小时
  recommend:
    ttl: 300000   # 推荐缓存5分钟
```

### 3. 超时配置

```yaml
gateway:
  backend:
    connect-timeout: 5000
    read-timeout: 10000
    retry-count: 3
```

## 监控和运维

### 1. 健康检查

```bash
# 网关健康检查
curl http://localhost:8081/mall-gateway/api/mall/health

# 后端连接检查
curl http://localhost:8081/mall-gateway/api/mall/health/backend
```

### 2. 指标监控

```bash
# 应用指标
curl http://localhost:8081/mall-gateway/actuator/metrics

# 健康状态
curl http://localhost:8081/mall-gateway/actuator/health
```

### 3. 日志管理

```bash
# 查看应用日志
docker logs -f mall-gateway

# 查看错误日志
docker logs mall-gateway 2>&1 | grep ERROR
```

## 故障排除

### 1. 常见问题

**问题**: 网关服务启动失败
```bash
# 检查端口占用
netstat -tlnp | grep 8081

# 检查日志
tail -f logs/mall-gateway.log
```

**问题**: 后端服务连接失败
```bash
# 检查后端服务状态
curl http://localhost:8080/api/health

# 检查网络连接
telnet localhost 8080
```

**问题**: Redis连接失败
```bash
# 检查Redis状态
redis-cli ping

# 检查Redis配置
redis-cli config get "*"
```

### 2. 性能调优

**高并发场景**:
```yaml
# 增加连接池大小
spring:
  datasource:
    hikari:
      maximum-pool-size: 100
  redis:
    lettuce:
      pool:
        max-active: 100
```

**内存优化**:
```bash
# JVM参数
java -Xms512m -Xmx2g -jar app.jar
```

## 安全配置

### 1. 网络安全

```yaml
# 限制访问来源
server:
  tomcat:
    remoteip:
      remote-ip-header: X-Forwarded-For
      protocol-header: X-Forwarded-Proto
```

### 2. 数据安全

```yaml
# 敏感信息加密
spring:
  datasource:
    password: ${DB_PASSWORD:}
  redis:
    password: ${REDIS_PASSWORD:}
```

## 扩展部署

### 1. 水平扩展

```yaml
# docker-compose.yml
services:
  mall-gateway-1:
    build: .
    ports:
      - "8081:8081"
  
  mall-gateway-2:
    build: .
    ports:
      - "8082:8081"
```

### 2. 负载均衡

```nginx
# nginx.conf
upstream mall_gateway {
    server mall-gateway-1:8081;
    server mall-gateway-2:8081;
}
```

## 备份和恢复

### 1. 配置备份

```bash
# 备份配置文件
cp -r src/main/resources/ config-backup/

# 备份Docker配置
cp docker-compose.yml docker-compose.yml.backup
```

### 2. 数据备份

```bash
# 备份Redis数据
redis-cli --rdb /backup/redis.rdb

# 备份数据库
mysqldump -u root -p benefit_enterprise > /backup/database.sql
```

## 更新和维护

### 1. 服务更新

```bash
# 停止服务
docker-compose down

# 更新镜像
docker-compose pull

# 启动服务
docker-compose up -d
```

### 2. 配置更新

```bash
# 更新配置文件
vim src/main/resources/application.yml

# 重新构建
mvn clean package
docker build -t benefit-mall-gateway .
```
