# 脚本文档

## 概述

本文档记录了Benefit Enterprise System中所有脚本的作用、使用方法和注意事项。

## 脚本列表

### 1. 微服务启动脚本

#### 1.1 start-all-services.sh (Linux/macOS)

**作用**: 启动所有微服务的统一脚本

**位置**: `/benefit-enterprise-system/start-all-services.sh`

**使用方法**:
```bash
# 启动所有服务
./start-all-services.sh start

# 停止所有服务
./start-all-services.sh stop

# 重启所有服务
./start-all-services.sh restart

# 查看服务状态
./start-all-services.sh status

# 查看服务日志
./start-all-services.sh logs

# 诊断启动失败原因
./start-all-services.sh diagnose

# 自动修复启动问题
./start-all-services.sh fix

# 查看帮助信息
./start-all-services.sh help
./start-all-services.sh -h
./start-all-services.sh --help

# 不带参数运行（显示帮助）
./start-all-services.sh
```

**功能特性**:
- 支持启动、停止、重启、状态检查、日志查看
- 自动检测服务运行状态
- 彩色输出，便于识别
- 支持后台运行
- 自动生成PID文件
- 支持日志轮转
- **新增**: 智能诊断启动失败原因
- **新增**: 自动修复常见启动问题

**服务列表**:
- benefit-mall-gateway (端口: 8080)
- benefit-user-service (端口: 8081)
- benefit-product-service (端口: 8082)
- benefit-order-service (端口: 8083)
- benefit-project-service (端口: 8084)
- benefit-wechat-service (端口: 8085)
- benefit-backend (端口: 8086)

#### 1.2 start-all-services.bat (Windows)

**作用**: Windows环境下的微服务启动脚本

**位置**: `/benefit-enterprise-system/start-all-services.bat`

**使用方法**:
```cmd
# 启动所有服务
start-all-services.bat start

# 停止所有服务
start-all-services.bat stop

# 重启所有服务
start-all-services.bat restart

# 查看服务状态
start-all-services.bat status

# 查看服务日志
start-all-services.bat logs

# 查看帮助信息
start-all-services.bat help
```

### 2. 诊断和修复功能

#### 2.1 智能诊断功能

**命令**: `./start-all-services.sh diagnose`

**功能**: 自动分析所有服务的启动失败原因

**诊断内容**:
- 依赖解析问题
- Bean依赖注入失败
- 数据库连接问题
- Redis连接问题
- 端口占用问题
- 配置文件问题
- 类路径问题
- Spring Boot启动问题

**输出示例**:
```
=== 诊断所有服务启动问题 ===
诊断 benefit-user-service 服务...
=== benefit-user-service 启动失败分析 ===
❌ Bean依赖注入失败
建议: 检查配置类和Bean定义
```

#### 2.2 自动修复功能

**命令**: `./start-all-services.sh fix`

**功能**: 自动修复常见的启动问题

**修复内容**:
- 添加缺失的依赖
- 创建必要的配置类
- 修复导入问题
- 重新安装共享库

**修复脚本**: `fix-startup-issues.sh`

### 3. 健康检查脚本

#### 3.1 health-check.sh

**作用**: 检查所有微服务的健康状态

**位置**: `/benefit-enterprise-system/health-check.sh`

**使用方法**:
```bash
# 检查所有服务健康状态
./health-check.sh

# 检查特定服务
./health-check.sh benefit-user-service

# 详细输出
./health-check.sh -v

# 静默模式
./health-check.sh -q
```

**功能特性**:
- 检查服务是否运行
- 检查端口是否监听
- 检查健康检查端点
- 支持超时设置
- 彩色输出状态
- 支持详细和静默模式

**检查的服务**:
- benefit-mall-gateway: http://localhost:8080/actuator/health
- benefit-user-service: http://localhost:8081/actuator/health
- benefit-product-service: http://localhost:8082/actuator/health
- benefit-order-service: http://localhost:8083/actuator/health
- benefit-project-service: http://localhost:8084/actuator/health
- benefit-wechat-service: http://localhost:8085/actuator/health
- benefit-backend: http://localhost:8086/actuator/health

### 3. 部署脚本

#### 3.1 deploy.sh

**作用**: 部署整个系统到生产环境

**位置**: `/benefit-enterprise-system/deploy.sh`

**使用方法**:
```bash
# 部署到生产环境
./deploy.sh

# 部署到测试环境
./deploy.sh test

# 部署到开发环境
./deploy.sh dev

# 强制重新部署
./deploy.sh --force

# 跳过测试
./deploy.sh --skip-tests
```

**功能特性**:
- 支持多环境部署
- 自动构建Docker镜像
- 数据库迁移
- 配置管理
- 回滚支持
- 健康检查

### 4. Docker Compose 脚本

#### 4.1 docker-compose.yml

**作用**: 本地开发环境的Docker编排

**位置**: `/benefit-enterprise-system/docker-compose.yml`

**使用方法**:
```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 查看服务状态
docker-compose ps

# 查看服务日志
docker-compose logs -f

# 重新构建并启动
docker-compose up --build -d
```

#### 4.2 docker-compose-complete.yml

**作用**: 完整的生产环境Docker编排，包含监控和日志

**位置**: `/benefit-enterprise-system/docker-compose-complete.yml`

**使用方法**:
```bash
# 启动完整环境
docker-compose -f docker-compose-complete.yml up -d

# 停止完整环境
docker-compose -f docker-compose-complete.yml down

# 查看所有服务
docker-compose -f docker-compose-complete.yml ps
```

**包含的服务**:
- 微服务集群
- MySQL数据库
- Redis缓存
- Nginx负载均衡
- Prometheus监控
- Grafana可视化
- ELK日志栈

### 5. 网关测试脚本

#### 5.1 test-gateway.sh

**作用**: 测试网关服务的功能

**位置**: `/benefit-mall-gateway/test-gateway.sh`

**使用方法**:
```bash
# 测试网关基本功能
./test-gateway.sh

# 测试特定端点
./test-gateway.sh /api/users/login

# 压力测试
./test-gateway.sh --stress

# 详细输出
./test-gateway.sh -v
```

## 脚本使用最佳实践

### 1. 启动顺序

建议按以下顺序启动服务：

1. **基础服务**: MySQL, Redis
2. **微服务**: 按依赖关系启动
3. **网关服务**: benefit-mall-gateway
4. **前端服务**: benefit-frontend, benefit-admin

### 2. 环境检查

在运行脚本前，确保：

```bash
# 检查Java版本
java -version

# 检查Maven版本
mvn -version

# 检查Docker版本
docker --version

# 检查端口占用
netstat -tulpn | grep :808
```

### 3. 日志管理

```bash
# 查看实时日志
./start-all-services.sh logs

# 查看特定服务日志
tail -f ./logs/benefit-user-service.log

# 清理旧日志
find ./logs -name "*.log" -mtime +7 -delete
```

### 4. 故障排除

#### 4.1 服务启动失败

```bash
# 智能诊断问题
./start-all-services.sh diagnose

# 自动修复问题
./start-all-services.sh fix

# 检查依赖
./start-all-services.sh status

# 查看错误日志
./start-all-services.sh logs

# 检查端口占用
lsof -i :8081
```

#### 4.2 健康检查失败

```bash
# 运行健康检查
./health-check.sh

# 检查特定服务
curl http://localhost:8081/actuator/health

# 查看服务状态
./start-all-services.sh status
```

### 5. 性能监控

```bash
# 检查服务资源使用
docker stats

# 检查系统资源
top
htop

# 检查网络连接
netstat -tulpn
```

## 环境变量配置

### 开发环境

```bash
export MYSQL_HOST=localhost
export MYSQL_PORT=3306
export REDIS_HOST=localhost
export REDIS_PORT=6379
```

### 生产环境

```bash
export MYSQL_HOST=mysql-cluster
export MYSQL_PORT=3306
export REDIS_HOST=redis-cluster
export REDIS_PORT=6379
export JWT_SECRET=your-production-secret
```

## 脚本维护

### 1. 添加新服务

1. 在 `start-all-services.sh` 中添加服务配置
2. 在 `health-check.sh` 中添加健康检查
3. 在 `docker-compose.yml` 中添加服务定义
4. 更新文档

### 2. 修改端口

1. 更新脚本中的端口配置
2. 更新 `application.yml` 配置
3. 更新健康检查脚本
4. 更新文档

### 3. 添加新功能

1. 遵循现有脚本的命名规范
2. 添加适当的错误处理
3. 添加日志输出
4. 更新帮助信息
5. 更新文档

## 常见问题

### Q1: 服务启动失败怎么办？

**A**: 
1. 运行智能诊断: `./start-all-services.sh diagnose`
2. 尝试自动修复: `./start-all-services.sh fix`
3. 检查依赖服务是否启动
4. 检查端口是否被占用
5. 查看错误日志
6. 检查配置文件

### Q2: 如何查看服务状态？

**A**: 
```bash
# 使用启动脚本
./start-all-services.sh status

# 使用健康检查
./health-check.sh

# 手动检查
ps aux | grep java
netstat -tulpn | grep :808
```

### Q3: 如何清理环境？

**A**: 
```bash
# 停止所有服务
./start-all-services.sh stop

# 清理Docker容器
docker-compose down -v

# 清理日志
rm -rf ./logs/*.log
```

### Q4: 如何调试服务？

**A**: 
```bash
# 查看实时日志
tail -f ./logs/benefit-user-service.log

# 使用健康检查
./health-check.sh -v

# 检查服务配置
cat benefit-user-service/src/main/resources/application.yml
```

## 更新日志

### v1.1.0 (2025-09-25)
- **新增**: 智能诊断功能 (`diagnose` 命令)
- **新增**: 自动修复功能 (`fix` 命令)
- **新增**: 详细的启动失败原因分析
- **新增**: 常见问题自动检测和修复
- **改进**: 增强的错误日志分析
- **改进**: 更友好的用户界面

### v1.0.0 (2025-09-25)
- 初始版本
- 支持所有微服务启动脚本
- 支持健康检查脚本
- 支持Docker Compose编排
- 支持部署脚本

---

**注意**: 本文档会随着系统更新而持续维护，请定期查看最新版本。
