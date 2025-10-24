@echo off
echo 🚀 开始运行 MinIO 文件上传测试...
echo =====================================

REM 检查 Java 环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误: 未找到 Java 环境，请先安装 Java 8 或更高版本
    pause
    exit /b 1
)

REM 检查 Maven 环境
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误: 未找到 Maven 环境，请先安装 Maven
    pause
    exit /b 1
)

echo ✅ Java 版本:
java -version 2>&1 | findstr "version"
echo ✅ Maven 版本:
mvn -version | findstr "Apache Maven"
echo.

REM 编译项目
echo 📦 正在编译项目...
call mvn clean compile test-compile

if %errorlevel% neq 0 (
    echo ❌ 编译失败，请检查代码错误
    pause
    exit /b 1
)

echo ✅ 编译成功
echo.

REM 运行测试
echo 🧪 正在运行 MinIO 测试...
call mvn exec:java -Dexec.mainClass="com.company.benefit.shared.MinioTestRunner" -Dexec.classpathScope=test

if %errorlevel% equ 0 (
    echo.
    echo 🎉 测试完成！
) else (
    echo.
    echo ❌ 测试执行失败
    pause
    exit /b 1
)

pause
