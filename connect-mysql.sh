#!/bin/bash

# MySQL连接脚本 - 支持中文显示
# 自动设置正确的字符集

echo "=========================================="
echo "连接到MySQL数据库 - $(date)"
echo "=========================================="

echo ""
echo "🔗 连接到benefit_system数据库..."
echo "----------------------------------------"
echo "数据库信息:"
echo "  主机: localhost:20083"
echo "  数据库: benefit_system"
echo "  用户: root"
echo "  字符集: utf8mb4"
echo ""

# 连接到MySQL并自动设置字符集
docker exec -it benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SET NAMES utf8mb4; USE benefit_system;"

echo ""
echo "✅ 连接结束"
echo "----------------------------------------"
echo "提示: 使用 --default-character-set=utf8mb4 参数确保中文正确显示"
echo "=========================================="