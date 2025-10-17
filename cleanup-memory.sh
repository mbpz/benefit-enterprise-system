#!/bin/bash

# 内存清理脚本
# 用于清理Docker缓存和释放系统内存

echo "=========================================="
echo "内存清理脚本 - $(date)"
echo "=========================================="

echo ""
echo "🧹 清理前系统状态:"
echo "----------------------------------------"
echo "内存使用:"
top -l 1 | grep "PhysMem"

echo ""
echo "Docker磁盘使用:"
docker system df

echo ""
echo "🔧 开始清理操作:"
echo "----------------------------------------"

# 1. 清理Docker构建缓存
echo "1. 清理Docker构建缓存..."
docker builder prune -f

# 2. 清理未使用的镜像
echo "2. 清理未使用的Docker镜像..."
docker image prune -f

# 3. 清理未使用的容器
echo "3. 清理未使用的Docker容器..."
docker container prune -f

# 4. 清理未使用的网络
echo "4. 清理未使用的Docker网络..."
docker network prune -f

# 5. 清理未使用的数据卷
echo "5. 清理未使用的Docker数据卷..."
docker volume prune -f

# 6. 清理系统缓存（macOS）
echo "6. 清理系统缓存..."
sudo purge

echo ""
echo "✅ 清理完成!"
echo "----------------------------------------"

echo ""
echo "🧹 清理后系统状态:"
echo "----------------------------------------"
echo "内存使用:"
top -l 1 | grep "PhysMem"

echo ""
echo "Docker磁盘使用:"
docker system df

echo ""
echo "=========================================="
echo "内存清理完成 - $(date)"
echo "=========================================="
