#!/bin/bash

# 微服务启动脚本
# 用于启动所有微服务

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志文件目录
LOG_DIR="./logs"
mkdir -p $LOG_DIR

# 服务列表
SERVICES=(
    "benefit-mall-gateway:8080"
    "benefit-user-service:8081"
    "benefit-product-service:8082"
    "benefit-order-service:8083"
    "benefit-project-service:8084"
    "benefit-wechat-service:8085"
    "benefit-backend:8086"
)

# 服务启动函数
start_service() {
    local service_name=$1
    local port=$2
    local service_dir="./$service_name"
    
    echo -e "${BLUE}正在启动 $service_name 服务...${NC}"
    
    # 检查服务目录是否存在
    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}错误: 服务目录 $service_dir 不存在${NC}"
        return 1
    fi
    
    # 检查端口是否被占用
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null ; then
        echo -e "${YELLOW}警告: 端口 $port 已被占用，跳过 $service_name 服务${NC}"
        return 1
    fi
    
    # 进入服务目录
    cd "$service_dir"
    
    # 检查是否有Maven项目
    if [ -f "pom.xml" ]; then
        echo -e "${GREEN}使用Maven启动 $service_name 服务${NC}"
        nohup mvn spring-boot:run > "../$LOG_DIR/$service_name.log" 2>&1 &
        local pid=$!
        echo $pid > "../$LOG_DIR/$service_name.pid"
        echo -e "${GREEN}$service_name 服务已启动，PID: $pid，端口: $port${NC}"
    else
        echo -e "${RED}错误: 未找到 pom.xml 文件${NC}"
        return 1
    fi
    
    # 返回上级目录
    cd ..
    
    # 等待服务启动
    sleep 3
    
    # 检查服务是否启动成功
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null ; then
        echo -e "${GREEN}✓ $service_name 服务启动成功${NC}"
    else
        echo -e "${RED}✗ $service_name 服务启动失败${NC}"
    fi
}

# 停止服务函数
stop_service() {
    local service_name=$1
    local pid_file="$LOG_DIR/$service_name.pid"
    
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if kill -0 $pid 2>/dev/null; then
            echo -e "${YELLOW}正在停止 $service_name 服务 (PID: $pid)...${NC}"
            kill $pid
            rm -f "$pid_file"
            echo -e "${GREEN}✓ $service_name 服务已停止${NC}"
        else
            echo -e "${YELLOW}$service_name 服务进程不存在${NC}"
            rm -f "$pid_file"
        fi
    else
        echo -e "${YELLOW}$service_name 服务未运行${NC}"
    fi
}

# 检查服务状态
check_service() {
    local service_name=$1
    local port=$2
    
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null ; then
        echo -e "${GREEN}✓ $service_name 服务正在运行 (端口: $port)${NC}"
        return 0
    else
        echo -e "${RED}✗ $service_name 服务未运行${NC}"
        return 1
    fi
}

# 显示帮助信息
show_help() {
    echo "微服务启动脚本"
    echo ""
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  start     启动所有微服务"
    echo "  stop      停止所有微服务"
    echo "  restart   重启所有微服务"
    echo "  status    检查服务状态"
    echo "  logs      查看服务日志"
    echo "  help      显示帮助信息"
    echo ""
    echo "示例:"
    echo "  $0 start     # 启动所有服务"
    echo "  $0 stop      # 停止所有服务"
    echo "  $0 status    # 检查服务状态"
}

# 查看日志
show_logs() {
    echo -e "${BLUE}可用的日志文件:${NC}"
    ls -la $LOG_DIR/*.log 2>/dev/null | while read line; do
        echo "  $line"
    done
    echo ""
    echo "查看特定服务日志:"
    echo "  tail -f $LOG_DIR/benefit-user-service.log"
    echo "  tail -f $LOG_DIR/benefit-product-service.log"
    echo "  tail -f $LOG_DIR/benefit-order-service.log"
    echo "  tail -f $LOG_DIR/benefit-project-service.log"
    echo "  tail -f $LOG_DIR/benefit-wechat-service.log"
    echo "  tail -f $LOG_DIR/benefit-backend.log"
    echo "  tail -f $LOG_DIR/benefit-mall-gateway.log"
}

# 主函数
main() {
    case "$1" in
        "start")
            echo -e "${GREEN}=== 启动所有微服务 ===${NC}"
            echo -e "${BLUE}服务列表:${NC}"
            for service in "${SERVICES[@]}"; do
                IFS=':' read -r name port <<< "$service"
                echo "  - $name (端口: $port)"
            done
            echo ""
            
            for service in "${SERVICES[@]}"; do
                IFS=':' read -r name port <<< "$service"
                start_service "$name" "$port"
                echo ""
            done
            
            echo -e "${GREEN}=== 服务启动完成 ===${NC}"
            echo -e "${BLUE}查看服务状态: $0 status${NC}"
            echo -e "${BLUE}查看服务日志: $0 logs${NC}"
            ;;
            
        "stop")
            echo -e "${YELLOW}=== 停止所有微服务 ===${NC}"
            for service in "${SERVICES[@]}"; do
                IFS=':' read -r name port <<< "$service"
                stop_service "$name"
            done
            echo -e "${GREEN}=== 所有服务已停止 ===${NC}"
            ;;
            
        "restart")
            echo -e "${YELLOW}=== 重启所有微服务 ===${NC}"
            $0 stop
            sleep 2
            $0 start
            ;;
            
        "status")
            echo -e "${BLUE}=== 服务状态检查 ===${NC}"
            for service in "${SERVICES[@]}"; do
                IFS=':' read -r name port <<< "$service"
                check_service "$name" "$port"
            done
            ;;
            
        "logs")
            show_logs
            ;;
            
        "help"|"-h"|"--help")
            show_help
            ;;
            
        *)
            if [ -z "$1" ]; then
                show_help
            else
                echo -e "${RED}错误: 未知选项 '$1'${NC}"
                echo ""
                show_help
                exit 1
            fi
            ;;
    esac
}

# 检查依赖
check_dependencies() {
    # 检查Java
    if ! command -v java &> /dev/null; then
        echo -e "${RED}错误: 未找到Java，请先安装Java${NC}"
        exit 1
    fi
    
    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}错误: 未找到Maven，请先安装Maven${NC}"
        exit 1
    fi
    
    # 检查lsof命令
    if ! command -v lsof &> /dev/null; then
        echo -e "${RED}错误: 未找到lsof命令，请先安装lsof${NC}"
        exit 1
    fi
}

# 脚本入口
echo -e "${GREEN}=== 微服务启动脚本 ===${NC}"
echo -e "${BLUE}版本: 1.0.0${NC}"
echo -e "${BLUE}作者: Benefit Enterprise System${NC}"
echo ""

# 检查依赖
check_dependencies

# 执行主函数
main "$@"
