# 商城网关服务架构说明

## 项目结构

```
benefit-mall-gateway/
├── pom.xml                          # Maven配置文件
├── README.md                        # 项目说明文档
├── ARCHITECTURE.md                  # 架构说明文档
├── start.sh                         # 启动脚本
└── src/main/
    ├── java/com/company/benefit/mall/gateway/
    │   ├── MallGatewayApplication.java          # 主启动类
    │   ├── controller/
    │   │   └── MallGatewayController.java       # 网关控制器
    │   ├── service/
    │   │   ├── MallGatewayService.java          # 服务接口
    │   │   └── impl/
    │   │       └── MallGatewayServiceImpl.java  # 服务实现
    │   ├── dto/                                 # 数据传输对象
    │   │   ├── ProductSummaryDto.java
    │   │   ├── ProductDetailDto.java
    │   │   ├── ProductQueryDto.java
    │   │   ├── CategoryDto.java
    │   │   ├── CategoryTreeDto.java
    │   │   ├── CartInfoDto.java
    │   │   ├── AddressDto.java
    │   │   └── OrderSummaryDto.java
    │   ├── common/
    │   │   └── ApiResponse.java                 # 统一响应格式
    │   └── config/
    │       ├── WebClientConfig.java             # WebClient配置
    │       └── CacheConfig.java                 # 缓存配置
    └── resources/
        └── application.yml                      # 应用配置文件
```

## 架构设计

### 1. 分层架构

```
┌─────────────────────────────────────┐
│            Controller Layer         │  ← REST API接口层
├─────────────────────────────────────┤
│            Service Layer            │  ← 业务逻辑层
├─────────────────────────────────────┤
│            DTO Layer                │  ← 数据传输对象层
├─────────────────────────────────────┤
│            Config Layer             │  ← 配置层
└─────────────────────────────────────┘
```

### 2. 服务调用流程

```
Frontend (benefit-frontend)
    ↓ HTTP Request
Mall Gateway (benefit-mall-gateway)
    ↓ WebClient Call
Backend Services (benefit-backend)
    ↓ Database Query
MySQL Database
```

### 3. 缓存策略

- **商品列表**: 10分钟缓存
- **商品详情**: 30分钟缓存  
- **分类信息**: 1小时缓存
- **推荐商品**: 5分钟缓存

### 4. 性能优化

1. **异步处理**: 使用Spring WebFlux实现异步非阻塞
2. **缓存机制**: Redis缓存热点数据
3. **连接池**: 数据库连接池优化
4. **响应压缩**: 启用GZIP压缩

## API接口设计

### 商品相关接口

| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 获取商品列表 | POST | `/api/mall/products/list` | 分页获取商品列表 |
| 获取商品详情 | POST | `/api/mall/products/detail` | 获取单个商品详情 |
| 搜索商品 | POST | `/api/mall/products/search` | 根据关键词搜索商品 |
| 获取推荐商品 | POST | `/api/mall/products/recommend` | 获取个性化推荐 |
| 获取热门商品 | POST | `/api/mall/products/hot` | 获取热门商品列表 |

### 分类相关接口

| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 获取分类列表 | POST | `/api/mall/categories/list` | 获取所有分类 |
| 获取分类树 | POST | `/api/mall/categories/tree` | 获取分类树结构 |

### 用户相关接口

| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 获取购物车 | POST | `/api/mall/cart/info` | 获取用户购物车信息 |
| 获取用户地址 | POST | `/api/mall/user/addresses` | 获取用户地址列表 |
| 获取用户订单 | POST | `/api/mall/orders/list` | 获取用户订单列表 |

## 部署架构

### 开发环境

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Mall Gateway  │    │   Backend       │
│   (Port 3000)   │───▶│   (Port 8081)   │───▶│   (Port 8080)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │     Redis       │
                       │   (Port 6379)   │
                       └─────────────────┘
```

### 生产环境

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Load Balancer │    │   Mall Gateway  │    │   Backend       │
│   (Nginx)       │───▶│   (Multiple)    │───▶│   (Multiple)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │   Redis Cluster │
                       └─────────────────┘
```

## 监控和运维

### 健康检查

- 服务健康检查: `GET /api/mall/health`
- 应用监控: `GET /mall-gateway/actuator/health`
- 指标监控: `GET /mall-gateway/actuator/metrics`

### 日志管理

- 应用日志: 使用Logback + Logstash
- 访问日志: Nginx访问日志
- 错误日志: 统一错误日志收集

### 性能监控

- 响应时间监控
- 吞吐量监控
- 错误率监控
- 缓存命中率监控

## 扩展性设计

### 水平扩展

- 无状态设计，支持多实例部署
- 负载均衡器分发请求
- 共享缓存和数据库

### 垂直扩展

- 增加服务器资源
- 优化JVM参数
- 调整连接池配置

## 安全考虑

### API安全

- 请求参数验证
- 响应数据过滤
- 接口访问频率限制

### 数据安全

- 敏感数据脱敏
- 传输加密
- 访问权限控制
