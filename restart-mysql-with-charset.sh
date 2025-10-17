#!/bin/bash

# 重启MySQL服务并应用新的字符集配置
# 确保MySQL使用utf8mb4字符集

echo "=========================================="
echo "重启MySQL服务 - 应用字符集配置 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "⚠️  警告: 此操作将重启MySQL服务!"
echo "----------------------------------------"
read -p "确认继续? (y/N): " confirm

if [[ $confirm != [yY] ]]; then
    echo "操作已取消"
    exit 0
fi

echo ""
echo "🔄 停止MySQL服务..."
echo "----------------------------------------"
docker-compose stop mysql

echo ""
echo "🗑️  清理MySQL容器..."
echo "----------------------------------------"
docker-compose rm -f mysql

echo ""
echo "🔧 创建MySQL配置目录..."
echo "----------------------------------------"
mkdir -p mysql

echo ""
echo "📋 检查配置文件..."
echo "----------------------------------------"
if [ -f "mysql/my.cnf" ]; then
    echo -e "${GREEN}✅ MySQL配置文件存在${NC}"
    echo "配置文件内容预览:"
    head -10 mysql/my.cnf
else
    echo -e "${RED}❌ MySQL配置文件不存在${NC}"
    echo "请确保 mysql/my.cnf 文件存在"
    exit 1
fi

echo ""
echo "🚀 启动MySQL服务..."
echo "----------------------------------------"
docker-compose up -d mysql

echo ""
echo "⏳ 等待MySQL启动..."
echo "----------------------------------------"
# 等待MySQL启动
for i in {1..30}; do
    if docker exec benefit-mysql mysqladmin ping -h localhost -u root -pRootPassword123! --silent 2>/dev/null; then
        echo -e "${GREEN}✅ MySQL启动成功${NC}"
        break
    else
        echo "等待MySQL启动... ($i/30)"
        sleep 2
    fi
done

# 检查MySQL是否启动成功
if ! docker exec benefit-mysql mysqladmin ping -h localhost -u root -pRootPassword123! --silent 2>/dev/null; then
    echo -e "${RED}❌ MySQL启动失败${NC}"
    echo "查看MySQL日志:"
    docker logs benefit-mysql --tail 20
    exit 1
fi

echo ""
echo "🔍 验证字符集配置..."
echo "----------------------------------------"

# 等待一下让MySQL完全启动
sleep 5

# 运行字符集配置测试
./test-mysql-charset-config.sh

echo ""
echo "🔄 重启相关微服务..."
echo "----------------------------------------"
echo "重启微服务以重新连接MySQL..."

# 重启所有依赖MySQL的服务
services=("benefit-user-service" "benefit-product-service" "benefit-order-service" "benefit-project-service" "benefit-wechat-service" "benefit-mall-gateway" "benefit-backend")

for service in "${services[@]}"; do
    echo "重启 $service..."
    docker-compose restart $service
    sleep 5
done

echo ""
echo "✅ MySQL重启完成!"
echo "----------------------------------------"
echo "修复内容:"
echo "1. 应用了新的MySQL字符集配置"
echo "2. 重启了MySQL服务"
echo "3. 验证了字符集配置"
echo "4. 重启了相关微服务"
echo ""
echo "现在MySQL默认使用utf8mb4字符集，中文注释将正确显示！"
echo ""
echo "使用方法:"
echo "  ./connect-mysql.sh  # 连接MySQL"
echo "  ./test-mysql-charset-config.sh  # 测试字符集配置"
echo ""
echo "=========================================="
echo "MySQL重启完成 - $(date)"
echo "=========================================="
