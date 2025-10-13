#!/bin/bash

# 构建所有项目的脚本
# 此脚本会预先构建所有Java应用和前端项目，然后Docker构建时直接复制构建产物

set -e

echo "开始构建所有项目..."

# 构建共享库
echo "1. 构建共享库..."
cd benefit-shared
mvn clean install -DskipTests
cd ..

# 构建Java应用
echo "2. 构建Java应用..."

# 构建后端服务
echo "  构建benefit-backend..."
cd benefit-backend
mvn clean package -DskipTests
cd ..

# 构建用户服务
echo "  构建benefit-user-service..."
cd benefit-user-service
mvn clean package -DskipTests
cd ..

# 构建商品服务
echo "  构建benefit-product-service..."
cd benefit-product-service
mvn clean package -DskipTests
cd ..

# 构建订单服务
echo "  构建benefit-order-service..."
cd benefit-order-service
mvn clean package -DskipTests
cd ..

# 构建项目服务
echo "  构建benefit-project-service..."
cd benefit-project-service
mvn clean package -DskipTests
cd ..

# 构建微信服务
echo "  构建benefit-wechat-service..."
cd benefit-wechat-service
mvn clean package -DskipTests
cd ..

# 构建网关
echo "  构建benefit-mall-gateway..."
cd benefit-mall-gateway
mvn clean package -DskipTests
cd ..

# 构建前端项目
echo "3. 构建前端项目..."

# 构建管理端前端
echo "  构建benefit-admin..."
cd benefit-admin
npm install
npm run build
cd ..

# 构建用户端前端
echo "  构建benefit-frontend..."
cd benefit-frontend
npm install
npm run build
cd ..

echo "所有项目构建完成！"
echo "现在可以运行 docker-compose up --build 来构建Docker镜像"
