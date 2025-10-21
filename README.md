# Benefit Enterprise System

## 项目简介

Benefit Enterprise System 是一个基于微服务架构的企业级福利管理系统，采用 Dubbo + Nacos 服务治理，为企业和员工提供完整的福利管理解决方案。

## 系统架构

### 微服务架构图
```
┌─────────────────┐    ┌─────────────────┐
│   benefit-admin │    │  benefit-frontend│
│   (管理前端)     │    │   (商城前端)     │
└─────────┬───────┘    └─────────┬───────┘
          │ HTTP                  │ HTTP
          ▼                      ▼
┌─────────────────┐    ┌─────────────────┐
│  benefit-backend │    │benefit-mall-gateway│
│   (管理服务)     │    │   (商城网关)     │
└─────────┬───────┘    └─────────┬───────┘
          │ Dubbo                │ Dubbo
          ▼                      ▼
┌─────────────────────────────────────────┐
│           微服务集群 (Nacos注册)          │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │user-svc │ │product- │ │order-svc│   │
│  │         │ │svc      │ │         │   │
│  └─────────┘ └─────────┘ └─────────┘   │
│  ┌─────────┐ ┌─────────┐              │
│  │project- │ │wechat-  │              │
│  │svc      │ │svc      │              │
│  └─────────┘ └─────────┘              │
└─────────────────────────────────────────┘
```

### 服务端口分配
| 服务 | HTTP端口 | Dubbo端口 | 角色 | 状态 |
|------|----------|-----------|------|------|
| benefit-user-service | 8081 | 20881 | 服务提供者 | ✅ 完成 |
| benefit-product-service | 8082 | 20882 | 服务提供者 | ✅ 完成 |
| benefit-order-service | 8083 | 20884 | 服务提供者 | ✅ 完成 |
| benefit-project-service | 8084 | 20885 | 服务提供者 | ✅ 完成 |
| benefit-wechat-service | 8085 | 20886 | 服务提供者 | ✅ 完成 |
| benefit-mall-gateway | 8080 | 20883 | 服务消费者 | ✅ 完成 |
| benefit-backend | 8086 | 20880 | 服务消费者 | ✅ 完成 |

## 项目结构

```
benefit-enterprise-system/
├── benefit-shared/             # 共享库 (Dubbo接口定义)
├── benefit-user-service/       # 用户服务 (端口: 8081)
├── benefit-product-service/    # 商品服务 (端口: 8082)
├── benefit-order-service/      # 订单服务 (端口: 8083)
├── benefit-project-service/    # 项目服务 (端口: 8084)
├── benefit-wechat-service/     # 微信服务 (端口: 8085)
├── benefit-mall-gateway/       # 商城网关 (端口: 8080)
├── benefit-backend/            # 管理服务 (端口: 8086)
├── benefit-admin/              # 管理端前端 (端口: 3002)
├── benefit-frontend/           # 商城端前端 (端口: 3000)
├── docker-compose.yml          # Docker编排文件
├── docker-compose.env          # 环境变量配置
├── start-all-services.sh       # 启动脚本
└── README.md                   # 项目说明
```

## 技术栈

### 前端技术
- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **Element Plus** - Vue 3 UI组件库 (管理端)
- **Vant** - 移动端Vue组件库 (商城端)
- **Pinia** - Vue状态管理库
- **Vue Router** - Vue官方路由管理器
- **Axios** - HTTP客户端

### 后端技术
- **Spring Boot 2.7.18** - Java企业级应用框架
- **Spring WebFlux** - 响应式Web框架 (网关)
- **MyBatis Plus** - MyBatis增强工具
- **MySQL 8.0** - 关系型数据库
- **Redis 6.2** - 内存数据库
- **Spring Security** - 安全框架
- **JWT** - JSON Web Token认证

### 微服务技术
- **Dubbo 3.0.9** - 高性能RPC框架
- **Nacos 2.5.1** - 服务注册与发现
- **Spring Cloud** - 微服务治理
- **Docker** - 容器化部署

### 架构模式
- **DDD** - 领域驱动设计
- **微服务架构** - 服务拆分和治理
- **RESTful API** - REST架构风格
- **响应式编程** - 异步非阻塞处理
- **RPC通信** - Dubbo高性能调用

## 快速开始

### 环境要求

- **Java**: JDK 8+
- **Node.js**: 16+
- **MySQL**: 8.0+
- **Redis**: 6.0+
- **Maven**: 3.6+
- **Docker**: 20.0+ (可选)

### 方式一：Docker Compose 启动 (推荐)

```bash
# 1. 克隆项目
git clone <repository-url>
cd benefit-enterprise-system

# 2. 启动所有服务
docker-compose up -d

# 3. 查看服务状态
docker-compose ps

# 4. 查看日志
docker-compose logs -f
```

### 方式二：本地开发启动

```bash
# 1. 启动基础设施
docker-compose up -d mysql redis nacos

# 2. 启动微服务 (按顺序启动)
cd benefit-user-service && mvn spring-boot:run &
cd benefit-product-service && mvn spring-boot:run &
cd benefit-project-service && mvn spring-boot:run &
cd benefit-wechat-service && mvn spring-boot:run &
cd benefit-order-service && mvn spring-boot:run &

# 3. 启动网关服务
cd benefit-mall-gateway && mvn spring-boot:run &
cd benefit-backend && mvn spring-boot:run &

# 4. 启动前端服务
cd benefit-admin && npm install && npm run dev &
cd benefit-frontend && npm install && npm run dev &
```

### 访问应用

- **管理端**: http://localhost:3002
- **商城端**: http://localhost:3000
- **Nacos控制台**: http://localhost:8848/nacos
- **服务端口**: 详见上方服务端口分配表

## 服务说明

### 前端服务

#### benefit-admin (管理端)
- **端口**: 3002
- **技术**: Vue 3 + Element Plus
- **功能**: 管理员后台管理界面
- **调用**: benefit-backend (管理服务)

#### benefit-frontend (商城端)
- **端口**: 3000
- **技术**: Vue 3 + Vant
- **功能**: 用户商城界面
- **调用**: benefit-mall-gateway (商城网关)

### 网关服务

#### benefit-mall-gateway (商城网关)
- **端口**: 8080 (HTTP) + 20883 (Dubbo)
- **技术**: Spring Boot + WebFlux + Dubbo
- **功能**: 为商城端提供统一API接口
- **调用**: 通过Dubbo调用微服务集群

#### benefit-backend (管理服务)
- **端口**: 8086 (HTTP) + 20880 (Dubbo)
- **技术**: Spring Boot + Dubbo
- **功能**: 为管理端提供API接口
- **调用**: 通过Dubbo调用微服务集群

### 微服务集群

#### benefit-user-service (用户服务)
- **端口**: 8081 (HTTP) + 20881 (Dubbo)
- **功能**: 用户管理、认证授权
- **数据库**: MySQL + Redis

#### benefit-product-service (商品服务)
- **端口**: 8082 (HTTP) + 20882 (Dubbo)
- **功能**: 商品管理、分类管理、库存管理
- **数据库**: MySQL + Redis

#### benefit-order-service (订单服务)
- **端口**: 8083 (HTTP) + 20884 (Dubbo)
- **功能**: 订单管理、支付处理
- **依赖**: benefit-product-service

#### benefit-project-service (项目服务)
- **端口**: 8084 (HTTP) + 20885 (Dubbo)
- **功能**: 项目管理、参与者管理
- **数据库**: MySQL

#### benefit-wechat-service (微信服务)
- **端口**: 8085 (HTTP) + 20886 (Dubbo)
- **功能**: 微信集成、消息推送
- **数据库**: MySQL

## 部署说明

### Docker部署

```bash
# 构建所有服务
docker-compose build

# 启动所有服务
docker-compose up -d

# build
docker-compose up --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
# 单独重新构建部分应用
docker-compose up --build --force-recreate -d benefit-product-service

```

### 生产环境部署

```bash
# 使用部署脚本
chmod +x deploy.sh
./deploy.sh
```

## 开发指南

### 1. 代码规范
- **Java**: 遵循阿里巴巴Java开发手册
- **Vue**: 遵循Vue官方风格指南
- **Git**: 遵循Conventional Commits规范

### 2. 分支管理
- **main**: 主分支，用于生产环境
- **develop**: 开发分支，用于集成测试
- **feature/***: 功能分支，用于新功能开发
- **hotfix/***: 热修复分支，用于紧急修复

### 3. 提交规范
```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式调整
refactor: 代码重构
test: 测试相关
chore: 构建过程或辅助工具的变动
```

## 监控和运维

### 健康检查
- **后端服务**: http://localhost:8080/actuator/health
- **网关服务**: http://localhost:8081/mall-gateway/api/mall/health

### 日志管理
- **应用日志**: logs/目录
- **访问日志**: Nginx访问日志
- **错误日志**: 统一错误日志收集

### 性能监控
- **应用监控**: Spring Boot Actuator
- **系统监控**: 系统资源监控
- **数据库监控**: 连接池监控

## 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

- **项目维护者**: [Your Name]
- **邮箱**: [your.email@example.com]
- **项目地址**: [https://github.com/your-username/benefit-enterprise-system]

## 更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 完成基础功能开发
- 实现微服务架构
- 完成DDD领域设计

---

**注意**: 这是一个企业级项目，请确保在生产环境中进行充分的测试和配置。