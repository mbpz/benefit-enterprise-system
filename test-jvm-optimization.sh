#!/bin/bash

# JVM优化测试脚本
# 用于测试JVM优化后的服务性能

echo "=========================================="
echo "JVM优化测试脚本 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "🔧 开始JVM优化测试..."
echo "----------------------------------------"

# 1. 构建所有服务
echo "1. 构建所有微服务..."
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

# 2. 重启一个服务进行测试
echo ""
echo "2. 重启benefit-backend服务进行测试..."
docker-compose stop benefit-backend
docker-compose up -d benefit-backend

# 等待服务启动
echo "3. 等待服务启动..."
sleep 30

# 4. 检查服务状态
echo "4. 检查服务状态..."
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep benefit-backend

# 5. 检查JVM参数
echo ""
echo "5. 检查JVM参数..."
if docker ps --format "{{.Names}}" | grep -q "benefit-backend"; then
    echo -e "${BLUE}benefit-backend JVM参数:${NC}"
    docker exec benefit-backend ps aux | grep java | grep -v grep
else
    echo -e "${RED}❌ benefit-backend 容器未运行${NC}"
fi

# 6. 检查内存使用
echo ""
echo "6. 检查内存使用情况..."
docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.MemPerc}}" | grep benefit

# 7. 检查GC日志
echo ""
echo "7. 检查GC日志..."
if docker exec benefit-backend test -f /app/logs/gc.log; then
    echo -e "${GREEN}✅ GC日志文件存在${NC}"
    echo "最近的GC记录:"
    docker exec benefit-backend tail -5 /app/logs/gc.log 2>/dev/null || echo "GC日志为空"
else
    echo -e "${YELLOW}⚠️  GC日志文件不存在${NC}"
fi

# 8. 运行JVM监控
echo ""
echo "8. 运行JVM监控..."
./monitor-jvm.sh

echo ""
echo "✅ JVM优化测试完成!"
echo "----------------------------------------"
echo "如果看到优化的JVM参数和正常的内存使用，说明JVM优化成功！"
echo ""
echo "下一步可以运行完整的部署脚本:"
echo "  ./deploy-with-jvm-optimization.sh"
echo ""
echo "=========================================="
echo "JVM优化测试完成 - $(date)"
echo "=========================================="
