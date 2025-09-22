# 企业福利系统

这是一个完整的企业福利系统，包含三个子项目：

## 项目结构

- **benefit-backend**: Spring Boot 后端服务
- **benefit-frontend**: Vue.js 前端用户界面
- **benefit-admin**: Vue.js 管理后台界面

## 本地运行指南

### 1. 后端服务 (benefit-backend)

```bash
# 进入后端目录
cd benefit-backend

# 安装依赖并启动
mvn spring-boot:run
```

**访问地址**: http://localhost:8080

### 2. 前端用户界面 (benefit-frontend)

```bash
# 进入前端目录
cd benefit-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

**访问地址**: http://localhost:3000

### 3. 管理后台 (benefit-admin)

```bash
# 进入管理后台目录
cd benefit-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

**访问地址**: http://localhost:3002

## 环境要求

### 后端环境
- JDK 1.8+
- Maven 3.6+
- MySQL 数据库
- Redis (可选)

### 前端环境
- Node.js 14.x+
- npm 或 pnpm

## 快速启动

1. 确保数据库已配置并启动
2. 按顺序启动：后端 → 前端 → 管理后台
3. 访问对应的地址进行测试

## 部署

使用 Docker 进行部署：

```bash
# 构建并启动所有服务
docker-compose up -d
```
