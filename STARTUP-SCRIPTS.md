# 微服务启动脚本说明

## 📋 概述

本项目提供了多种启动微服务的方式，包括本地启动脚本和Docker容器化启动。

## 🚀 启动方式

### 1. 本地启动脚本

#### Linux/macOS
```bash
# 启动所有服务
./start-all-services.sh start

# 停止所有服务
./start-all-services.sh stop

# 重启所有服务
./start-all-services.sh restart

# 检查服务状态
./start-all-services.sh status

# 查看服务日志
./start-all-services.sh logs

# 显示帮助信息
./start-all-services.sh help
```

#### Windows
```cmd
REM 启动所有服务
start-all-services.bat start

REM 停止所有服务
start-all-services.bat stop

REM 重启所有服务
start-all-services.bat restart

REM 检查服务状态
start-all-services.bat status

REM 查看服务日志
start-all-services.bat logs

REM 显示帮助信息
start-all-services.bat help
```

### 2. Docker容器化启动

#### 启动所有服务（包括数据库）
```bash
# 启动所有服务
docker-compose -f docker-compose-services.yml up -d

# 查看服务状态
docker-compose -f docker-compose-services.yml ps

# 查看服务日志
docker-compose -f docker-compose-services.yml logs -f

# 停止所有服务
docker-compose -f docker-compose-services.yml down
```

#### 仅启动微服务（使用外部数据库）
```bash
# 启动微服务
docker-compose -f docker-compose-services.yml up -d benefit-mall-gateway benefit-user-service benefit-product-service benefit-order-service benefit-project-service benefit-wechat-service benefit-backend

# 停止微服务
docker-compose -f docker-compose-services.yml stop benefit-mall-gateway benefit-user-service benefit-product-service benefit-order-service benefit-project-service benefit-wechat-service benefit-backend
```

## 📊 服务端口分配

| 服务名称 | 端口 | 功能描述 |
|---------|------|---------|
| benefit-mall-gateway | 8080 | 商城网关服务 |
| benefit-user-service | 8081 | 用户服务 |
| benefit-product-service | 8082 | 商品服务 |
| benefit-order-service | 8083 | 订单服务 |
| benefit-project-service | 8084 | 项目服务 |
| benefit-wechat-service | 8085 | 微信服务 |
| benefit-backend | 8086 | 管理端服务 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |

## 🔧 环境要求

### 本地启动要求
- **Java**: JDK 8 或更高版本
- **Maven**: 3.6 或更高版本
- **MySQL**: 8.0 或更高版本
- **Redis**: 6.0 或更高版本
- **操作系统**: Linux/macOS/Windows

### Docker启动要求
- **Docker**: 20.10 或更高版本
- **Docker Compose**: 2.0 或更高版本
- **内存**: 至少 4GB 可用内存
- **磁盘**: 至少 10GB 可用空间

## 📝 启动前准备

### 1. 数据库准备
```sql
-- 创建数据库
CREATE DATABASE benefit_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户
CREATE USER 'benefit_user'@'%' IDENTIFIED BY 'benefit_pass';
GRANT ALL PRIVILEGES ON benefit_system.* TO 'benefit_user'@'%';
FLUSH PRIVILEGES;
```

### 2. 环境变量配置
```bash
# 微信配置（可选）
export WECHAT_APP_ID=your-wechat-app-id
export WECHAT_APP_SECRET=your-wechat-app-secret
export WECHAT_MCH_ID=your-wechat-mch-id
export WECHAT_MCH_KEY=your-wechat-mch-key
```

### 3. 日志目录创建
```bash
# 创建日志目录
mkdir -p logs
```

## 🚀 快速启动

### 方式一：本地启动（推荐开发环境）
```bash
# 1. 确保MySQL和Redis已启动
# 2. 执行启动脚本
./start-all-services.sh start

# 3. 检查服务状态
./start-all-services.sh status
```

### 方式二：Docker启动（推荐生产环境）
```bash
# 1. 启动所有服务
docker-compose -f docker-compose-services.yml up -d

# 2. 检查服务状态
docker-compose -f docker-compose-services.yml ps

# 3. 查看服务日志
docker-compose -f docker-compose-services.yml logs -f
```

## 🔍 服务监控

### 健康检查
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

### 服务日志
```bash
# 查看特定服务日志
tail -f logs/benefit-user-service.log
tail -f logs/benefit-product-service.log
tail -f logs/benefit-order-service.log
tail -f logs/benefit-project-service.log
tail -f logs/benefit-wechat-service.log
tail -f logs/benefit-backend.log
tail -f logs/benefit-mall-gateway.log
```

## 🛠️ 故障排除

### 常见问题

#### 1. 端口被占用
```bash
# 检查端口占用
lsof -i :8080
lsof -i :8081
lsof -i :8082
lsof -i :8083
lsof -i :8084
lsof -i :8085
lsof -i :8086

# 杀死占用端口的进程
kill -9 <PID>
```

#### 2. 数据库连接失败
```bash
# 检查MySQL服务状态
systemctl status mysql
# 或
brew services list | grep mysql

# 检查数据库连接
mysql -h localhost -u root -p
```

#### 3. Redis连接失败
```bash
# 检查Redis服务状态
systemctl status redis
# 或
brew services list | grep redis

# 检查Redis连接
redis-cli ping
```

#### 4. 服务启动失败
```bash
# 查看服务日志
tail -f logs/benefit-*-service.log

# 检查服务配置
cat benefit-*-service/src/main/resources/application.yml
```

### 日志分析

#### 1. 启动日志
```bash
# 查看启动日志
grep "Started" logs/benefit-*-service.log
```

#### 2. 错误日志
```bash
# 查看错误日志
grep "ERROR" logs/benefit-*-service.log
```

#### 3. 数据库连接日志
```bash
# 查看数据库连接日志
grep "database" logs/benefit-*-service.log
```

## 📚 高级配置

### 1. 自定义启动参数
```bash
# 修改启动脚本中的JVM参数
export JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC"
```

### 2. 环境特定配置
```bash
# 使用生产环境配置
export SPRING_PROFILES_ACTIVE=prod
```

### 3. 集群部署
```bash
# 修改端口配置
export USER_SERVICE_PORT=8081
export PRODUCT_SERVICE_PORT=8082
export ORDER_SERVICE_PORT=8083
```

## 🎯 最佳实践

### 1. 开发环境
- 使用本地启动脚本
- 开启调试日志
- 使用本地数据库

### 2. 测试环境
- 使用Docker启动
- 配置测试数据库
- 启用监控

### 3. 生产环境
- 使用Docker Compose
- 配置生产数据库
- 启用完整监控
- 配置负载均衡

## 📞 支持

如果遇到问题，请检查：
1. 服务日志文件
2. 数据库连接状态
3. 端口占用情况
4. 环境变量配置

**启动脚本使用完成！** 🎉
