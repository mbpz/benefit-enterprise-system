# 商城网关 DDD 模块结构

## 项目结构图

```
benefit-mall-gateway/
├── src/main/java/com/company/benefit/mall/gateway/
│   ├── modules/                          # 领域模块
│   │   ├── category/                    # 分类模块
│   │   │   ├── domain/                  # 领域层
│   │   │   │   ├── entity/
│   │   │   │   │   └── Category.java
│   │   │   │   └── service/
│   │   │   │       ├── CategoryDomainService.java
│   │   │   │       └── impl/
│   │   │   │           └── CategoryDomainServiceImpl.java
│   │   │   ├── application/             # 应用层
│   │   │   │   └── service/
│   │   │   │       ├── CategoryApplicationService.java
│   │   │   │       └── impl/
│   │   │   │           └── CategoryApplicationServiceImpl.java
│   │   │   └── infrastructure/          # 基础设施层
│   │   │       ├── controller/
│   │   │       │   └── CategoryController.java
│   │   │       └── repository/
│   │   │           ├── CategoryRepository.java
│   │   │           └── impl/
│   │   │               └── CategoryRepositoryImpl.java
│   │   ├── product/                     # 商品模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   └── Product.java
│   │   │   │   └── service/
│   │   │   │       ├── ProductDomainService.java
│   │   │   │       └── impl/
│   │   │   │           └── ProductDomainServiceImpl.java
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   ├── search/                      # 搜索模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   └── SearchResult.java
│   │   │   │   └── service/
│   │   │   │       ├── SearchDomainService.java
│   │   │   │       └── impl/
│   │   │   │           └── SearchDomainServiceImpl.java
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   ├── cart/                        # 购物车模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   ├── Cart.java
│   │   │   │   │   └── CartItem.java
│   │   │   │   └── service/
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   ├── payment/                     # 支付模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   └── Payment.java
│   │   │   │   └── service/
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   ├── order/                       # 订单模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   ├── Order.java
│   │   │   │   │   └── OrderItem.java
│   │   │   │   └── service/
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   ├── address/                     # 收货地址模块
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   └── Address.java
│   │   │   │   └── service/
│   │   │   ├── application/
│   │   │   └── infrastructure/
│   │   └── user/                        # 用户信息模块
│   │       ├── domain/
│   │       │   ├── entity/
│   │       │   │   └── User.java
│   │       │   └── service/
│   │       ├── application/
│   │       └── infrastructure/
│   ├── infrastructure/                 # 基础设施层
│   │   └── controller/
│   │       └── MallGatewayController.java
│   ├── common/                          # 通用组件
│   │   └── ApiResponse.java
│   ├── config/                          # 配置类
│   │   ├── WebClientConfig.java
│   │   ├── CacheConfig.java
│   │   └── BackendServiceConfig.java
│   ├── exception/                       # 异常处理
│   │   └── GatewayExceptionHandler.java
│   └── MallGatewayApplication.java      # 主启动类
└── src/main/resources/
    ├── application.yml                  # 配置文件
    ├── application-prod.yml            # 生产环境配置
    └── logback-spring.xml              # 日志配置
```

## 模块依赖关系

```
┌─────────────────────────────────────────────────────────────┐
│                    Infrastructure Layer                     │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │ Controllers │ │ Repositories│ │   Configs   │          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
└─────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                   Application Layer                         │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │   Services  │ │     DTOs    │ │  Commands   │          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
└─────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                     Domain Layer                            │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │  Entities   │ │   Services  │ │ Repositories│          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
└─────────────────────────────────────────────────────────────┘
```

## 模块职责划分

### 1. 分类模块 (Category)
- **职责**: 商品分类管理
- **核心功能**: 分类树构建、分类路径计算
- **API接口**: `/api/mall/categories/*`

### 2. 商品模块 (Product)
- **职责**: 商品信息管理
- **核心功能**: 商品验证、评分计算、推荐逻辑
- **API接口**: `/api/mall/products/*`

### 3. 搜索模块 (Search)
- **职责**: 商品搜索服务
- **核心功能**: 搜索建议、相关性计算、结果过滤
- **API接口**: `/api/mall/search/*`

### 4. 购物车模块 (Cart)
- **职责**: 购物车管理
- **核心功能**: 商品添加、数量更新、金额计算
- **API接口**: `/api/mall/cart/*`

### 5. 支付模块 (Payment)
- **职责**: 支付处理
- **核心功能**: 支付创建、状态管理、退款处理
- **API接口**: `/api/mall/payment/*`

### 6. 订单模块 (Order)
- **职责**: 订单管理
- **核心功能**: 订单创建、状态流转、订单查询
- **API接口**: `/api/mall/orders/*`

### 7. 收货地址模块 (Address)
- **职责**: 收货地址管理
- **核心功能**: 地址验证、默认地址设置
- **API接口**: `/api/mall/addresses/*`

### 8. 用户信息模块 (User)
- **职责**: 用户信息管理
- **核心功能**: 用户信息维护、等级管理、积分管理
- **API接口**: `/api/mall/users/*`

## 技术特性

### 1. 领域驱动设计
- 每个模块都有清晰的业务边界
- 领域实体包含业务行为
- 领域服务处理复杂业务逻辑

### 2. 分层架构
- 领域层：业务核心逻辑
- 应用层：用例编排
- 基础设施层：技术实现

### 3. 依赖注入
- 使用Spring的依赖注入
- 接口与实现分离
- 便于测试和扩展

### 4. 缓存优化
- Redis缓存热点数据
- 多级缓存策略
- 提升系统性能

### 5. 异步处理
- WebFlux异步非阻塞
- 高并发处理能力
- 响应式编程模型

## 扩展性设计

### 1. 水平扩展
- 每个模块可独立部署
- 支持负载均衡
- 微服务架构基础

### 2. 功能扩展
- 新功能通过新模块实现
- 现有模块不受影响
- 插件化架构

### 3. 性能扩展
- 连接池优化
- 缓存策略调整
- 异步处理优化

## 总结

通过DDD架构设计，商城网关具有以下优势：

1. **清晰的业务边界**: 每个模块职责明确
2. **高内聚低耦合**: 模块间依赖最小化
3. **易于维护**: 业务逻辑集中在领域层
4. **易于扩展**: 新功能通过新模块实现
5. **易于测试**: 每层都可以独立测试

这种架构设计使得系统更加健壮、可维护，并且能够很好地支持业务的发展需求。
