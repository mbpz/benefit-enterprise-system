# 完整微服务Docker Compose部署指南

## 📋 概述

本Docker Compose配置包含完整的微服务架构，包括所有微服务、管理端、前端应用以及监控系统。

## 🏗️ 架构组件

### 微服务层
- **benefit-mall-gateway** (8080): 商城网关服务
- **benefit-user-service** (8081): 用户服务
- **benefit-product-service** (8082): 商品服务
- **benefit-order-service** (8083): 订单服务
- **benefit-project-service** (8084): 项目服务
- **benefit-wechat-service** (8085): 微信服务
- **benefit-admin-service** (8086): 管理端服务

### 前端应用层
- **benefit-frontend** (80): H5前端应用
- **benefit-admin** (3001): PC管理端应用

### 基础设施层
- **MySQL** (3306): 数据库
- **Redis** (6379): 缓存
- **Nginx** (443): 负载均衡和反向代理

### 监控层
- **Prometheus** (9090): 指标收集
- **Grafana** (3000): 可视化监控
- **Elasticsearch** (9200): 日志存储
- **Kibana** (5601): 日志分析
- **Logstash** (5044): 日志处理

## 🚀 快速启动

### 1. 启动所有服务
```bash
# 启动所有服务
docker-compose -f docker-compose-complete.yml up -d

# 查看服务状态
docker-compose -f docker-compose-complete.yml ps

# 查看服务日志
docker-compose -f docker-compose-complete.yml logs -f
```

### 2. 启动特定服务组
```bash
# 仅启动微服务
docker-compose -f docker-compose-complete.yml up -d benefit-mall-gateway benefit-user-service benefit-product-service benefit-order-service benefit-project-service benefit-wechat-service benefit-admin-service

# 仅启动前端应用
docker-compose -f docker-compose-complete.yml up -d benefit-frontend benefit-admin

# 仅启动监控服务
docker-compose -f docker-compose-complete.yml up -d prometheus grafana elasticsearch kibana logstash
```

### 3. 停止服务
```bash
# 停止所有服务
docker-compose -f docker-compose-complete.yml down

# 停止并删除数据卷
docker-compose -f docker-compose-complete.yml down -v
```

## 📊 服务端口分配

| 服务名称 | 端口 | 访问地址 | 功能描述 |
|---------|------|---------|---------|
| benefit-mall-gateway | 8080 | http://localhost:8080 | 商城网关服务 |
| benefit-user-service | 8081 | http://localhost:8081 | 用户服务 |
| benefit-product-service | 8082 | http://localhost:8082 | 商品服务 |
| benefit-order-service | 8083 | http://localhost:8083 | 订单服务 |
| benefit-project-service | 8084 | http://localhost:8084 | 项目服务 |
| benefit-wechat-service | 8085 | http://localhost:8085 | 微信服务 |
| benefit-admin-service | 8086 | http://localhost:8086 | 管理端服务 |
| benefit-frontend | 80 | http://localhost | H5前端应用 |
| benefit-admin | 3001 | http://localhost:3001 | PC管理端应用 |
| MySQL | 3306 | localhost:3306 | 数据库 |
| Redis | 6379 | localhost:6379 | 缓存 |
| Nginx | 443 | https://localhost | 负载均衡 |
| Prometheus | 9090 | http://localhost:9090 | 指标监控 |
| Grafana | 3000 | http://localhost:3000 | 可视化监控 |
| Elasticsearch | 9200 | http://localhost:9200 | 日志存储 |
| Kibana | 5601 | http://localhost:5601 | 日志分析 |

## 🔧 配置说明

### 1. 环境变量配置
```bash
# 复制环境变量文件
cp docker-compose.env .env

# 编辑环境变量
vim .env
```

### 2. Nginx配置
- 配置文件: `nginx/nginx.conf`
- 支持HTTP和HTTPS
- 负载均衡和反向代理
- 安全头配置

### 3. 监控配置
- Prometheus配置: `monitoring/prometheus.yml`
- Grafana数据源: `monitoring/grafana/datasources/prometheus.yml`
- Logstash配置: `monitoring/logstash/logstash.conf`

## 📝 使用指南

### 1. 访问应用
```bash
# H5前端应用
http://localhost

# PC管理端应用
http://localhost:3001

# 管理端API
http://localhost:8086/api/admin/

# 商城API
http://localhost:8080/api/mall/
```

### 2. 监控访问
```bash
# Prometheus监控
http://localhost:9090

# Grafana可视化
http://localhost:3000
用户名: admin
密码: admin

# Kibana日志分析
http://localhost:5601
```

### 3. 健康检查
```bash
# 检查所有服务健康状态
curl http://localhost:8080/actuator/health  # 网关
curl http://localhost:8081/actuator/health  # 用户服务
curl http://localhost:8082/actuator/health  # 商品服务
curl http://localhost:8083/actuator/health  # 订单服务
curl http://localhost:8084/actuator/health  # 项目服务
curl http://localhost:8085/actuator/health  # 微信服务
curl http://localhost:8086/actuator/health  # 管理端服务
```

## 🛠️ 开发环境

### 1. 本地开发
```bash
# 启动基础设施
docker-compose -f docker-compose-complete.yml up -d mysql redis

# 本地启动微服务
./start-all-services.sh start
```

### 2. 调试模式
```bash
# 启动调试服务
docker-compose -f docker-compose-complete.yml up -d mysql redis prometheus grafana

# 本地启动微服务进行调试
mvn spring-boot:run
```

## 🚀 生产环境

### 1. 生产部署
```bash
# 使用生产配置启动
docker-compose -f docker-compose-complete.yml -f docker-compose.prod.yml up -d

# 配置SSL证书
# 1. 将SSL证书放入 nginx/ssl/ 目录
# 2. 修改 nginx/nginx.conf 中的SSL配置
# 3. 重启Nginx服务
```

### 2. 扩展配置
```bash
# 水平扩展服务
docker-compose -f docker-compose-complete.yml up -d --scale benefit-user-service=3 --scale benefit-product-service=3

# 配置负载均衡
# 修改 nginx/nginx.conf 中的upstream配置
```

## 🔍 故障排除

### 1. 服务启动失败
```bash
# 查看服务日志
docker-compose -f docker-compose-complete.yml logs benefit-user-service

# 检查服务状态
docker-compose -f docker-compose-complete.yml ps

# 重启服务
docker-compose -f docker-compose-complete.yml restart benefit-user-service
```

### 2. 数据库连接问题
```bash
# 检查MySQL服务
docker-compose -f docker-compose-complete.yml logs mysql

# 连接数据库
docker exec -it benefit-mysql mysql -u root -p
```

### 3. 缓存连接问题
```bash
# 检查Redis服务
docker-compose -f docker-compose-complete.yml logs redis

# 连接Redis
docker exec -it benefit-redis redis-cli
```

### 4. 监控问题
```bash
# 检查Prometheus
docker-compose -f docker-compose-complete.yml logs prometheus

# 检查Grafana
docker-compose -f docker-compose-complete.yml logs grafana
```

## 📚 最佳实践

### 1. 资源管理
```bash
# 设置资源限制
docker-compose -f docker-compose-complete.yml up -d --scale benefit-user-service=2 --scale benefit-product-service=2
```

### 2. 数据备份
```bash
# 备份MySQL数据
docker exec benefit-mysql mysqldump -u root -p benefit_system > backup.sql

# 备份Redis数据
docker exec benefit-redis redis-cli BGSAVE
```

### 3. 日志管理
```bash
# 查看服务日志
docker-compose -f docker-compose-complete.yml logs -f benefit-user-service

# 清理日志
docker system prune -f
```

## 🎯 性能优化

### 1. 数据库优化
- 配置MySQL连接池
- 启用查询缓存
- 优化索引

### 2. 缓存优化
- 配置Redis集群
- 设置缓存策略
- 监控缓存命中率

### 3. 应用优化
- 启用Gzip压缩
- 配置CDN
- 优化静态资源

## 📞 支持

### 1. 常见问题
- 端口冲突: 检查端口占用
- 内存不足: 增加Docker内存限制
- 网络问题: 检查Docker网络配置

### 2. 日志分析
- 应用日志: 查看容器日志
- 系统日志: 查看Docker日志
- 监控日志: 查看Prometheus/Grafana日志

**完整微服务Docker Compose部署完成！** 🎉
