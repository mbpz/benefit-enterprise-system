#!/bin/bash

echo "🚀 开始运行 MinIO 文件上传测试..."
echo "====================================="

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到 Java 环境，请先安装 Java 8 或更高版本"
    exit 1
fi

# 检查 Maven 环境
if ! command -v mvn &> /dev/null; then
    echo "❌ 错误: 未找到 Maven 环境，请先安装 Maven"
    exit 1
fi

echo "✅ Java 版本: $(java -version 2>&1 | head -n 1)"
echo "✅ Maven 版本: $(mvn -version | head -n 1)"
echo ""

# 编译项目
echo "📦 正在编译项目..."
mvn clean compile test-compile

if [ $? -ne 0 ]; then
    echo "❌ 编译失败，请检查代码错误"
    exit 1
fi

echo "✅ 编译成功"
echo ""

# 运行测试
echo "🧪 正在运行 MinIO 测试..."
mvn exec:java -Dexec.mainClass="com.company.benefit.shared.MinioTestRunner" -Dexec.classpathScope=test

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 测试完成！"
else
    echo ""
    echo "❌ 测试执行失败"
    exit 1
fi
