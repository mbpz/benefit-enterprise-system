@echo off
REM 微服务启动脚本 (Windows版本)
REM 用于启动所有微服务

setlocal enabledelayedexpansion

REM 设置颜色输出
set "RED=[91m"
set "GREEN=[92m"
set "YELLOW=[93m"
set "BLUE=[94m"
set "NC=[0m"

REM 日志文件目录
set "LOG_DIR=.\logs"
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

REM 服务列表
set "SERVICES=benefit-mall-gateway:8080,benefit-user-service:8081,benefit-product-service:8082,benefit-order-service:8083,benefit-project-service:8084,benefit-wechat-service:8085,benefit-backend:8086"

REM 启动服务函数
:start_service
set "service_name=%~1"
set "port=%~2"
set "service_dir=.\%service_name%"

echo %BLUE%正在启动 %service_name% 服务...%NC%

REM 检查服务目录是否存在
if not exist "%service_dir%" (
    echo %RED%错误: 服务目录 %service_dir% 不存在%NC%
    exit /b 1
)

REM 检查端口是否被占用
netstat -an | findstr ":%port% " | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo %YELLOW%警告: 端口 %port% 已被占用，跳过 %service_name% 服务%NC%
    exit /b 1
)

REM 进入服务目录
cd /d "%service_dir%"

REM 检查是否有Maven项目
if exist "pom.xml" (
    echo %GREEN%使用Maven启动 %service_name% 服务%NC%
    start /b mvn spring-boot:run > "..\%LOG_DIR%\%service_name%.log" 2>&1
    echo %GREEN%%service_name% 服务已启动，端口: %port%%NC%
) else (
    echo %RED%错误: 未找到 pom.xml 文件%NC%
    exit /b 1
)

REM 返回上级目录
cd /d ".."

REM 等待服务启动
timeout /t 3 /nobreak >nul

REM 检查服务是否启动成功
netstat -an | findstr ":%port% " | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo %GREEN%✓ %service_name% 服务启动成功%NC%
) else (
    echo %RED%✗ %service_name% 服务启动失败%NC%
)

exit /b 0

REM 停止服务函数
:stop_service
set "service_name=%~1"
set "pid_file=%LOG_DIR%\%service_name%.pid"

if exist "%pid_file%" (
    set /p pid=<"%pid_file%"
    tasklist /FI "PID eq !pid!" 2>NUL | find /I "!pid!" >NUL
    if not errorlevel 1 (
        echo %YELLOW%正在停止 %service_name% 服务 (PID: !pid!)...%NC%
        taskkill /PID !pid! /F >nul 2>&1
        del "%pid_file%" >nul 2>&1
        echo %GREEN%✓ %service_name% 服务已停止%NC%
    ) else (
        echo %YELLOW%%service_name% 服务进程不存在%NC%
        del "%pid_file%" >nul 2>&1
    )
) else (
    echo %YELLOW%%service_name% 服务未运行%NC%
)

exit /b 0

REM 检查服务状态
:check_service
set "service_name=%~1"
set "port=%~2"

netstat -an | findstr ":%port% " | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo %GREEN%✓ %service_name% 服务正在运行 (端口: %port%)%NC%
    exit /b 0
) else (
    echo %RED%✗ %service_name% 服务未运行%NC%
    exit /b 1
)

REM 显示帮助信息
:show_help
echo 微服务启动脚本
echo.
echo 用法: %0 [选项]
echo.
echo 选项:
echo   start     启动所有微服务
echo   stop      停止所有微服务
echo   restart   重启所有微服务
echo   status    检查服务状态
echo   logs      查看服务日志
echo   help      显示帮助信息
echo.
echo 示例:
echo   %0 start     # 启动所有服务
echo   %0 stop      # 停止所有服务
echo   %0 status    # 检查服务状态

exit /b 0

REM 查看日志
:show_logs
echo %BLUE%可用的日志文件:%NC%
dir /b "%LOG_DIR%\*.log" 2>nul
echo.
echo 查看特定服务日志:
echo   type "%LOG_DIR%\benefit-user-service.log"
echo   type "%LOG_DIR%\benefit-product-service.log"
echo   type "%LOG_DIR%\benefit-order-service.log"
echo   type "%LOG_DIR%\benefit-project-service.log"
echo   type "%LOG_DIR%\benefit-wechat-service.log"
echo   type "%LOG_DIR%\benefit-backend.log"
echo   type "%LOG_DIR%\benefit-mall-gateway.log"

exit /b 0

REM 主函数
:main
if "%1"=="start" goto start_all
if "%1"=="stop" goto stop_all
if "%1"=="restart" goto restart_all
if "%1"=="status" goto status_all
if "%1"=="logs" goto show_logs
if "%1"=="help" goto show_help
if "%1"=="-h" goto show_help
if "%1"=="--help" goto show_help
if "%1"=="" goto show_help

echo %RED%错误: 未知选项 '%1'%NC%
echo.
goto show_help

:start_all
echo %GREEN%=== 启动所有微服务 ===%NC%
echo %BLUE%服务列表:%NC%
echo   - benefit-mall-gateway (端口: 8080)
echo   - benefit-user-service (端口: 8081)
echo   - benefit-product-service (端口: 8082)
echo   - benefit-order-service (端口: 8083)
echo   - benefit-project-service (端口: 8084)
echo   - benefit-wechat-service (端口: 8085)
echo   - benefit-backend (端口: 8086)
echo.

call :start_service "benefit-mall-gateway" "8080"
call :start_service "benefit-user-service" "8081"
call :start_service "benefit-product-service" "8082"
call :start_service "benefit-order-service" "8083"
call :start_service "benefit-project-service" "8084"
call :start_service "benefit-wechat-service" "8085"
call :start_service "benefit-backend" "8086"

echo %GREEN%=== 服务启动完成 ===%NC%
echo %BLUE%查看服务状态: %0 status%NC%
echo %BLUE%查看服务日志: %0 logs%NC%
goto end

:stop_all
echo %YELLOW%=== 停止所有微服务 ===%NC%
call :stop_service "benefit-mall-gateway"
call :stop_service "benefit-user-service"
call :stop_service "benefit-product-service"
call :stop_service "benefit-order-service"
call :stop_service "benefit-project-service"
call :stop_service "benefit-wechat-service"
call :stop_service "benefit-backend"
echo %GREEN%=== 所有服务已停止 ===%NC%
goto end

:restart_all
echo %YELLOW%=== 重启所有微服务 ===%NC%
call :stop_all
timeout /t 2 /nobreak >nul
call :start_all
goto end

:status_all
echo %BLUE%=== 服务状态检查 ===%NC%
call :check_service "benefit-mall-gateway" "8080"
call :check_service "benefit-user-service" "8081"
call :check_service "benefit-product-service" "8082"
call :check_service "benefit-order-service" "8083"
call :check_service "benefit-project-service" "8084"
call :check_service "benefit-wechat-service" "8085"
call :check_service "benefit-backend" "8086"
goto end

:end
exit /b 0

REM 检查依赖
:check_dependencies
REM 检查Java
java -version >nul 2>&1
if errorlevel 1 (
    echo %RED%错误: 未找到Java，请先安装Java%NC%
    exit /b 1
)

REM 检查Maven
mvn -version >nul 2>&1
if errorlevel 1 (
    echo %RED%错误: 未找到Maven，请先安装Maven%NC%
    exit /b 1
)

exit /b 0

REM 脚本入口
echo %GREEN%=== 微服务启动脚本 ===%NC%
echo %BLUE%版本: 1.0.0%NC%
echo %BLUE%作者: Benefit Enterprise System%NC%
echo.

REM 检查依赖
call :check_dependencies

REM 执行主函数
call :main %*
