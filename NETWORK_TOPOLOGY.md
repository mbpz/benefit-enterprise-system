# 企业福利系统网络拓扑结构

## 网络架构图

```
外部网络 (Host网络)
    ↓
Docker自定义网络: app-network (benefit-app-network)
    ├── 前端服务 (暴露端口)
    │   ├── benefit-frontend (20081:80) - 用户端前端
    │   └── benefit-admin (20080:80) - 管理端前端
    │
    ├── 后端网关 (内部服务)
    │   ├── benefit-mall-gateway (8080:8080) - API网关
    │   └── benefit-backend (8086:8086) - 管理端后端
    │
    ├── 业务服务 (内部服务)
    │   ├── benefit-user-service (${USER_SERVICE_PORT}:8081) - 用户服务
    │   ├── benefit-product-service (${PRODUCT_SERVICE_PORT}:8082) - 商品服务
    │   ├── benefit-order-service (${ORDER_SERVICE_PORT}:8083) - 订单服务
    │   ├── benefit-project-service (${PROJECT_SERVICE_PORT}:8084) - 项目服务
    │   └── benefit-wechat-service (${WECHAT_SERVICE_PORT}:8085) - 微信服务
    │
    └── 基础设施 (暴露端口)
        ├── benefit-nacos (20082:8848, 9848:9848) - 服务注册中心
        ├── benefit-mysql (20083:3306) - 数据库
        └── benefit-redis (20084:6379) - 缓存
```

## 网络配置说明

### 1. 自定义网络
- **网络名称**: `benefit-app-network`
- **驱动类型**: `bridge`
- **作用**: 所有服务都在同一个自定义网络中，可以相互通信

### 2. 服务分类

#### 前端服务 (对外暴露)
- **benefit-frontend**: 用户端前端，端口 20081
- **benefit-admin**: 管理端前端，端口 20080

#### 后端网关 (内部服务)
- **benefit-mall-gateway**: API网关，端口 8080
- **benefit-backend**: 管理端后端，端口 8086

#### 业务服务 (内部服务)
- **benefit-user-service**: 用户服务，端口 8081
- **benefit-product-service**: 商品服务，端口 8082
- **benefit-order-service**: 订单服务，端口 8083
- **benefit-project-service**: 项目服务，端口 8084
- **benefit-wechat-service**: 微信服务，端口 8085

#### 基础设施 (对外暴露)
- **benefit-nacos**: 服务注册中心，端口 20082
- **benefit-mysql**: 数据库，端口 20083
- **benefit-redis**: 缓存，端口 20084

### 3. 网络通信

#### 内部通信
- 所有服务都在 `app-network` 中，可以通过容器名称相互访问
- 例如：`benefit-frontend` 可以通过 `http://benefit-mall-gateway:8080` 访问网关

#### 外部访问
- 只有前端服务和基础设施服务暴露外部端口
- 业务服务通过网关统一对外提供服务
- 管理端通过管理端后端直接对外提供服务

### 4. 服务依赖关系

```
基础设施层:
mysql, redis, nacos (并行启动)

业务服务层:
benefit-user-service, benefit-product-service, benefit-project-service, benefit-wechat-service
(依赖: mysql, redis, nacos)

订单服务:
benefit-order-service
(依赖: mysql, redis, nacos, benefit-product-service)

网关层:
benefit-mall-gateway, benefit-backend
(依赖: mysql, redis, nacos)

前端层:
benefit-frontend (依赖: benefit-mall-gateway)
benefit-admin (依赖: benefit-backend)
```

## 优势

1. **网络隔离**: 所有服务在独立的自定义网络中，与外部网络隔离
2. **服务发现**: 通过容器名称进行服务发现，无需IP地址
3. **安全控制**: 只有必要的服务暴露外部端口
4. **统一管理**: 所有服务在同一个网络中，便于管理和监控
5. **扩展性**: 可以轻松添加新的服务到网络中
