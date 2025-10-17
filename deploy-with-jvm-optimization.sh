#!/bin/bash

# JVM优化部署脚本
# 用于重新构建和部署带有JVM优化的服务

echo "=========================================="
echo "JVM优化部署脚本 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}❌ Docker未运行，请先启动Docker${NC}"
    exit 1
fi

echo ""
echo "🔧 开始JVM优化部署..."
echo "----------------------------------------"

# 停止现有服务
echo "1. 停止现有服务..."
docker-compose down

# 清理旧的镜像
echo "2. 清理旧的镜像..."
docker image prune -f

# 重新构建服务
echo "3. 重新构建服务..."
services=("benefit-backend" "benefit-user-service" "benefit-product-service" "benefit-order-service" "benefit-project-service" "benefit-wechat-service" "benefit-mall-gateway")

for service in "${services[@]}"; do
    echo -e "${BLUE}构建 ${service}...${NC}"
    docker-compose build $service
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ ${service} 构建成功${NC}"
    else
        echo -e "${RED}❌ ${service} 构建失败${NC}"
        exit 1
    fi
done

# 启动基础设施服务
echo "4. 启动基础设施服务..."
docker-compose up -d mysql redis nacos

# 等待基础设施服务就绪
echo "5. 等待基础设施服务就绪..."
sleep 30

# 启动微服务
echo "6. 启动微服务..."
docker-compose up -d benefit-user-service benefit-product-service benefit-order-service benefit-project-service benefit-wechat-service

# 等待微服务就绪
echo "7. 等待微服务就绪..."
sleep 60

# 启动网关和后端服务
echo "8. 启动网关和后端服务..."
docker-compose up -d benefit-mall-gateway benefit-backend

# 等待所有服务就绪
echo "9. 等待所有服务就绪..."
sleep 30

# 检查服务状态
echo "10. 检查服务状态..."
echo "----------------------------------------"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "📊 内存使用情况:"
echo "----------------------------------------"
docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.MemPerc}}" | grep benefit

echo ""
echo "🔍 JVM监控:"
echo "----------------------------------------"
./monitor-jvm.sh

echo ""
echo "✅ JVM优化部署完成!"
echo "----------------------------------------"
echo "服务访问地址:"
echo "  - 用户端前端: http://localhost:20081"
echo "  - 管理端前端: http://localhost:20080"
echo "  - Nacos控制台: http://localhost:20082/nacos/"
echo "  - MySQL数据库: localhost:20083"
echo "  - Redis缓存: localhost:20084"

echo ""
echo "监控脚本:"
echo "  - 系统监控: ./monitor-system.sh"
echo "  - JVM监控: ./monitor-jvm.sh"
echo "  - 性能分析: ./analyze-jvm-performance.sh"
echo "  - 内存清理: ./cleanup-memory.sh"

echo ""
echo "=========================================="
echo "JVM优化部署完成 - $(date)"
echo "=========================================="
