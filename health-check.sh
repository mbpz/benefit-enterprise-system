#!/bin/bash
set -e

echo "🏥 企业福利系统健康检查"

# 检查目录结构
echo "🔍 检查项目结构..."
REQUIRED_DIRS=("benefit-backend" "benefit-frontend")
for dir in "${REQUIRED_DIRS[@]}"; do
    if [ ! -d "$dir" ]; then
        echo "❌ 缺少目录: $dir"
        exit 1
    fi
done
echo "✅ 目录结构正常"

# 检查后端
echo "🔍 检查后端..."
if [ -f "benefit-backend/pom.xml" ]; then
    echo "✅ 后端pom.xml存在"
else
    echo "❌ 后端pom.xml缺失"
fi

# 检查前端
echo "🔍 检查前端..."
if [ -f "benefit-frontend/package.json" ]; then
    echo "✅ 前端package.json存在"
else
    echo "❌ 前端package.json缺失"
fi

# 检查配置文件
echo "🔍 检查配置文件..."
CONFIG_FILES=(
    "benefit-backend/src/main/resources/application.yml"
    "benefit-backend/sql/benefit_system_ddl.sql"
    "benefit-frontend/vite.config.js"
)

for file in "${CONFIG_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "✅ $file 存在"
    else
        echo "❌ $file 缺失"
    fi
done

# 检查进程
echo "🔍 检查运行进程..."
JAVA_PID=$(pgrep -f "benefit-backend")
NODE_PID=$(pgrep -f "vite")

if [ ! -z "$JAVA_PID" ]; then
    echo "🟢 后端服务正在运行 (PID: $JAVA_PID)"
else
    echo "🔴 后端服务未运行"
fi

if [ ! -z "$NODE_PID" ]; then
    echo "🟢 前端服务正在运行 (PID: $NODE_PID)"
else
    echo "🔴 前端服务未运行"
fi

echo ""
echo "✅ 健康检查完成！"