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

# 服务列表 - 按依赖关系排序启动
# 1. 先启动微服务（无依赖）
# 2. 再启动网关服务（依赖微服务）
# 3. 最后启动管理服务（依赖微服务）
SERVICES=(
    "benefit-user-service:8081"
    "benefit-product-service:8082"
    "benefit-order-service:8083"
    "benefit-project-service:8084"
    "benefit-wechat-service:8085"
    "benefit-mall-gateway:8080"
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
        
        # 启动服务并捕获输出
        nohup mvn spring-boot:run > "../$LOG_DIR/$service_name.log" 2>&1 &
        local pid=$!
        echo $pid > "../$LOG_DIR/$service_name.pid"
        echo -e "${GREEN}$service_name 服务已启动，PID: $pid，端口: $port${NC}"
        
        # 等待服务启动，根据服务类型设置不同等待时间
        echo -e "${BLUE}等待 $service_name 服务启动...${NC}"
        if [[ "$service_name" == *"gateway"* ]] || [[ "$service_name" == *"backend"* ]]; then
            # 网关和管理服务需要更长时间启动
            sleep 15
        else
            # 微服务启动时间较短
            sleep 8
        fi
        
        # 检查服务是否启动成功
        if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null ; then
            echo -e "${GREEN}✓ $service_name 服务启动成功${NC}"
            
            # 对网关和管理服务进行健康检查
            if [[ "$service_name" == *"gateway"* ]] || [[ "$service_name" == *"backend"* ]]; then
                echo -e "${BLUE}对 $service_name 进行健康检查...${NC}"
                health_check "$service_name" "$port"
            fi
        else
            echo -e "${RED}✗ $service_name 服务启动失败${NC}"
            echo -e "${YELLOW}正在分析启动失败原因...${NC}"
            
            # 分析启动失败原因
            analyze_startup_failure "$service_name" "$port"
        fi
    else
        echo -e "${RED}错误: 未找到 pom.xml 文件${NC}"
        return 1
    fi
    
    # 返回上级目录
    cd ..
}

# 健康检查函数
health_check() {
    local service_name=$1
    local port=$2
    local max_attempts=10
    local attempt=1
    
    echo -e "${BLUE}等待 $service_name 服务完全启动...${NC}"
    
    while [ $attempt -le $max_attempts ]; do
        echo -e "${YELLOW}健康检查尝试 $attempt/$max_attempts...${NC}"
        
        # 尝试访问服务的健康检查端点
        if [[ "$service_name" == *"gateway"* ]]; then
            # 商城网关健康检查
            if curl -s -f "http://localhost:$port/mall-gateway/api/mall/health" >/dev/null 2>&1; then
                echo -e "${GREEN}✓ $service_name 健康检查通过${NC}"
                return 0
            fi
        elif [[ "$service_name" == *"backend"* ]]; then
            # 管理服务健康检查
            if curl -s -f "http://localhost:$port/api/admin/health" >/dev/null 2>&1; then
                echo -e "${GREEN}✓ $service_name 健康检查通过${NC}"
                return 0
            fi
        else
            # 微服务健康检查
            if curl -s -f "http://localhost:$port/actuator/health" >/dev/null 2>&1; then
                echo -e "${GREEN}✓ $service_name 健康检查通过${NC}"
                return 0
            fi
        fi
        
        sleep 3
        attempt=$((attempt + 1))
    done
    
    echo -e "${YELLOW}⚠ $service_name 健康检查超时，但服务可能仍在启动中${NC}"
    return 1
}

# 分析启动失败原因
analyze_startup_failure() {
    local service_name=$1
    local port=$2
    local log_file="$LOG_DIR/$service_name.log"
    
    echo -e "${YELLOW}=== $service_name 启动失败分析 ===${NC}"
    
    # 检查日志文件是否存在
    if [ ! -f "$log_file" ]; then
        echo -e "${RED}错误: 日志文件 $log_file 不存在${NC}"
        return 1
    fi
    
    # 检查常见的启动失败原因
    echo -e "${BLUE}检查常见问题...${NC}"
    
    # 1. 检查依赖问题
    if grep -q "Could not resolve dependencies" "$log_file"; then
        echo -e "${RED}❌ 依赖解析失败${NC}"
        echo -e "${YELLOW}建议: 运行 'mvn clean install' 安装依赖${NC}"
        grep -A 5 -B 5 "Could not resolve dependencies" "$log_file"
    fi
    
    # 2. 检查Bean创建问题
    if grep -q "required a bean of type" "$log_file"; then
        echo -e "${RED}❌ Bean依赖注入失败${NC}"
        echo -e "${YELLOW}建议: 检查配置类和Bean定义${NC}"
        grep -A 3 -B 3 "required a bean of type" "$log_file"
    fi
    
    # 3. 检查数据库连接问题
    if grep -q "Connection refused" "$log_file" || grep -q "Unknown database" "$log_file"; then
        echo -e "${RED}❌ 数据库连接失败${NC}"
        echo -e "${YELLOW}建议: 检查MySQL服务是否启动，数据库是否存在${NC}"
        grep -A 3 -B 3 -i "connection\|database" "$log_file"
    fi
    
    # 4. 检查Redis连接问题
    if grep -q "Connection refused" "$log_file" && grep -q "redis" "$log_file"; then
        echo -e "${RED}❌ Redis连接失败${NC}"
        echo -e "${YELLOW}建议: 检查Redis服务是否启动${NC}"
    fi
    
    # 5. 检查端口占用问题
    if grep -q "Address already in use" "$log_file"; then
        echo -e "${RED}❌ 端口被占用${NC}"
        echo -e "${YELLOW}建议: 检查端口 $port 是否被其他进程占用${NC}"
    fi
    
    # 6. 检查配置文件问题
    if grep -q "Could not resolve placeholder" "$log_file"; then
        echo -e "${RED}❌ 配置参数解析失败${NC}"
        echo -e "${YELLOW}建议: 检查application.yml配置文件${NC}"
        grep -A 2 -B 2 "Could not resolve placeholder" "$log_file"
    fi
    
    # 7. 检查类路径问题
    if grep -q "ClassNotFoundException\|NoClassDefFoundError" "$log_file"; then
        echo -e "${RED}❌ 类路径问题${NC}"
        echo -e "${YELLOW}建议: 检查依赖是否正确安装${NC}"
        grep -A 2 -B 2 "ClassNotFoundException\|NoClassDefFoundError" "$log_file"
    fi
    
    # 8. 检查Spring Boot启动问题
    if grep -q "Application run failed" "$log_file"; then
        echo -e "${RED}❌ Spring Boot应用启动失败${NC}"
        echo -e "${YELLOW}建议: 检查应用配置和依赖${NC}"
        grep -A 5 -B 5 "Application run failed" "$log_file"
    fi
    
    # 显示最近的错误日志
    echo -e "${BLUE}最近的错误日志:${NC}"
    tail -20 "$log_file" | grep -E "(ERROR|FATAL|Exception|Failed)" || echo "未找到明显错误信息"
    
    echo -e "${BLUE}完整日志文件: $log_file${NC}"
    echo -e "${YELLOW}查看完整日志: tail -f $log_file${NC}"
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
    echo "  diagnose  诊断启动失败原因"
    echo "  fix       自动修复启动问题"
    echo "  help      显示帮助信息"
    echo ""
    echo "示例:"
    echo "  $0 start     # 启动所有服务"
    echo "  $0 stop      # 停止所有服务"
    echo "  $0 status    # 检查服务状态"
    echo "  $0 diagnose  # 诊断启动问题"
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
            echo ""
            echo -e "${BLUE}=== 前端访问地址 ===${NC}"
            echo -e "${GREEN}管理端 (benefit-admin):${NC}"
            echo -e "  访问地址: http://localhost:3002"
            echo -e "  后端API: http://localhost:8086/api"
            echo ""
            echo -e "${GREEN}商城端 (benefit-frontend):${NC}"
            echo -e "  访问地址: http://localhost:3000"
            echo -e "  后端API: http://localhost:8080/api"
            echo ""
            echo -e "${BLUE}=== 服务管理命令 ===${NC}"
            echo -e "  查看服务状态: $0 status"
            echo -e "  查看服务日志: $0 logs"
            echo -e "  停止所有服务: $0 stop"
            echo -e "  重启所有服务: $0 restart"
            echo ""
            echo -e "${YELLOW}注意: 前端服务需要单独启动${NC}"
            echo -e "  管理端: cd benefit-admin && npm run dev"
            echo -e "  商城端: cd benefit-frontend && npm run dev"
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
            
        "diagnose")
            echo -e "${BLUE}=== 诊断所有服务启动问题 ===${NC}"
            for service in "${SERVICES[@]}"; do
                IFS=':' read -r name port <<< "$service"
                if ! check_service "$name" "$port" >/dev/null 2>&1; then
                    echo -e "${YELLOW}诊断 $name 服务...${NC}"
                    analyze_startup_failure "$name" "$port"
                    echo ""
                fi
            done
            ;;
            
        "fix")
            echo -e "${BLUE}=== 自动修复启动问题 ===${NC}"
            echo -e "${YELLOW}正在运行修复脚本...${NC}"
            if [ -f "./fix-startup-issues.sh" ]; then
                ./fix-startup-issues.sh
            else
                echo -e "${RED}错误: 修复脚本不存在${NC}"
            fi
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
