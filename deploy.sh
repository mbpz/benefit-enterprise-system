#!/bin/bash
set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 显示帮助信息
show_help() {
    echo -e "${GREEN}🚀 企业福利系统微服务一键部署脚本${NC}"
    echo -e "${BLUE}版本: 2.0.0 - 微服务架构${NC}"
    echo ""
    echo -e "${YELLOW}用法: $0 [选项]${NC}"
    echo ""
    echo -e "${BLUE}选项:${NC}"
    echo -e "  -h, --help     显示帮助信息"
    echo -e "  -f, --full      完整部署模式 (所有微服务)"
    echo -e "  -q, --quick     快速部署模式 (核心服务)"
    echo -e "  -d, --dev       开发部署模式 (开发环境)"
    echo ""
    echo -e "${BLUE}示例:${NC}"
    echo -e "  $0              # 交互式部署"
    echo -e "  $0 --full       # 完整部署"
    echo -e "  $0 --quick      # 快速部署"
    echo -e "  $0 --dev        # 开发部署"
    echo ""
    echo -e "${YELLOW}部署模式说明:${NC}"
    echo -e "${BLUE}  完整部署: 所有微服务 + 基础设施 (生产环境)${NC}"
    echo -e "${BLUE}  快速部署: 核心服务 + 基础设施 (测试环境)${NC}"
    echo -e "${BLUE}  开发部署: 基础服务 + 开发工具 (开发环境)${NC}"
}

# 检查命令行参数
if [ "$1" = "-h" ] || [ "$1" = "--help" ]; then
    show_help
    exit 0
fi

echo -e "${GREEN}🚀 企业福利系统微服务一键部署脚本${NC}"
echo -e "${BLUE}版本: 2.0.0 - 微服务架构${NC}"
echo -e "${YELLOW}📋 系统环境检查${NC}"

# 处理命令行参数
DEPLOY_FULL=false
DEPLOY_QUICK=false
DEPLOY_DEV=false

case "$1" in
    -f|--full)
        echo -e "${GREEN}✅ 命令行选择完整部署模式${NC}"
        DEPLOY_FULL=true
        ;;
    -q|--quick)
        echo -e "${GREEN}✅ 命令行选择快速部署模式${NC}"
        DEPLOY_QUICK=true
        ;;
    -d|--dev)
        echo -e "${GREEN}✅ 命令行选择开发部署模式${NC}"
        DEPLOY_DEV=true
        ;;
    *)
        # 交互式选择部署模式
        echo -e "\n${YELLOW}🎯 请选择部署模式：${NC}"
        echo -e "${BLUE}1) 完整部署 (所有微服务 + 基础设施)${NC}"
        echo -e "${BLUE}2) 快速部署 (仅核心服务)${NC}"
        echo -e "${BLUE}3) 开发部署 (本地开发环境)${NC}"
        read -p "请选择 (1-3): " DEPLOY_MODE

        case $DEPLOY_MODE in
            1)
                echo -e "${GREEN}✅ 选择完整部署模式${NC}"
                DEPLOY_FULL=true
                ;;
            2)
                echo -e "${GREEN}✅ 选择快速部署模式${NC}"
                DEPLOY_QUICK=true
                ;;
            3)
                echo -e "${GREEN}✅ 选择开发部署模式${NC}"
                DEPLOY_DEV=true
                ;;
            *)
                echo -e "${RED}❌ 无效选择，使用默认完整部署模式${NC}"
                DEPLOY_FULL=true
                ;;
        esac
        ;;
esac

# 检查必要工具
check_command() {
    command -v $1 >/dev/null 2>&1 || { echo >&2 "${RED}需要 $1 但未安装${NC}"; exit 1; }
}

check_command docker
check_command docker-compose

# 设置工作目录
WORK_DIR=$(pwd)
cd "$WORK_DIR"

# 检查项目结构
echo -e "${YELLOW}🔍 检查微服务项目结构...${NC}"
REQUIRED_DIRS=(
    "benefit-backend" 
    "benefit-frontend" 
    "benefit-admin"
    "benefit-user-service"
    "benefit-product-service"
    "benefit-order-service"
    "benefit-project-service"
    "benefit-wechat-service"
    "benefit-mall-gateway"
    "benefit-shared"
)
for dir in "${REQUIRED_DIRS[@]}"; do
    if [ ! -d "$dir" ]; then
        echo -e "${RED}❌ 缺少微服务目录: $dir${NC}"
        exit 1
    else
        echo -e "${GREEN}✅ 微服务目录存在: $dir${NC}"
    fi
done

# 检查关键文件
echo -e "${YELLOW}📄 检查关键配置文件...${NC}"
CONFIG_FILES=(
    "docker-compose.yml"
    "docker-compose.env"
    "benefit-backend/Dockerfile"
    "benefit-frontend/Dockerfile"
    "benefit-frontend/nginx.conf"
    "benefit-admin/Dockerfile"
    "benefit-admin/nginx.conf"
    "benefit-user-service/Dockerfile"
    "benefit-product-service/Dockerfile"
    "benefit-order-service/Dockerfile"
    "benefit-project-service/Dockerfile"
    "benefit-wechat-service/Dockerfile"
    "benefit-mall-gateway/Dockerfile"
    "nginx/nginx.conf"
)

MISSING_FILES=()
for file in "${CONFIG_FILES[@]}"; do
    if [ ! -f "$file" ]; then
        echo -e "${RED}❌ 缺失: $file${NC}"
        MISSING_FILES+=("$file")
    else
        echo -e "${GREEN}✅ 存在: $file${NC}"
    fi
done

# 如果有缺失文件，提示用户
if [ ${#MISSING_FILES[@]} -gt 0 ]; then
    echo -e "${RED}⚠️ 发现以下文件缺失，请先创建：${NC}"
    for file in "${MISSING_FILES[@]}"; do
        echo -e "   $file"
    done
    exit 1
fi

# 提示输入配置信息
echo -e "\n${YELLOW}🔐 请输入系统配置信息：${NC}"
read -p "MySQL数据库密码 (默认: benefit123): " MYSQL_PASSWORD
read -p "Redis密码 (默认: benefit123): " REDIS_PASSWORD
read -p "Nacos密码 (默认: nacos): " NACOS_PASSWORD

echo -e "\n${YELLOW}🔐 微信配置信息（可选）：${NC}"
read -p "公众号AppID (回车跳过): " WECHAT_MP_APPID
read -p "公众号AppSecret (回车跳过): " WECHAT_MP_APPSECRET
read -p "微信支付商户号 (回车跳过): " WECHAT_MCH_ID
read -p "微信支付API密钥 (回车跳过): " WECHAT_PAY_KEY

# 创建环境变量文件
cat > .env << EOF
# 数据库配置
MYSQL_PASSWORD=${MYSQL_PASSWORD:-benefit123}
REDIS_PASSWORD=${REDIS_PASSWORD:-benefit123}
NACOS_PASSWORD=${NACOS_PASSWORD:-nacos}

# 微信配置
WECHAT_MP_APPID=${WECHAT_MP_APPID:-your_appid}
WECHAT_MP_APPSECRET=${WECHAT_MP_APPSECRET:-your_secret}
WECHAT_MCH_ID=${WECHAT_MCH_ID:-your_mchid}
WECHAT_PAY_KEY=${WECHAT_PAY_KEY:-your_pay_key}

# JWT配置
JWT_SECRET=benefit-enterprise-system-secret-key
JWT_EXPIRATION=86400

# 服务端口配置
BACKEND_PORT=8086
GATEWAY_PORT=8080
USER_SERVICE_PORT=8081
PRODUCT_SERVICE_PORT=8082
ORDER_SERVICE_PORT=8083
PROJECT_SERVICE_PORT=8084
WECHAT_SERVICE_PORT=8085
ADMIN_PORT=3002
FRONTEND_PORT=3000
EOF

echo -e "\n${YELLOW}📦 开始构建并启动微服务...${NC}"

# 构建共享库
echo -e "${BLUE}🔨 构建共享库...${NC}"
cd benefit-shared && mvn clean install -DskipTests
cd ..

# 根据部署模式启动服务
if [ "$DEPLOY_FULL" = true ]; then
    echo -e "${BLUE}🚀 完整部署模式 - 启动所有服务...${NC}"
    
    # 启动基础设施服务
    echo -e "${BLUE}🚀 启动基础设施服务 (MySQL, Redis, Nacos)...${NC}"
    docker-compose up -d mysql redis nacos
    
    # 等待基础设施服务启动
    echo -e "${YELLOW}⏳ 等待基础设施服务启动（60秒）...${NC}"
    sleep 60
    
    # 启动所有微服务
    echo -e "${BLUE}🚀 启动所有微服务...${NC}"
    docker-compose up -d benefit-user-service benefit-product-service benefit-order-service benefit-project-service benefit-wechat-service benefit-mall-gateway benefit-backend benefit-frontend benefit-admin
    
elif [ "$DEPLOY_QUICK" = true ]; then
    echo -e "${BLUE}🚀 快速部署模式 - 启动核心服务...${NC}"
    
    # 启动基础设施服务
    echo -e "${BLUE}🚀 启动基础设施服务 (MySQL, Redis)...${NC}"
    docker-compose up -d mysql redis
    
    # 等待基础设施服务启动
    echo -e "${YELLOW}⏳ 等待基础设施服务启动（30秒）...${NC}"
    sleep 30
    
    # 启动核心服务
    echo -e "${BLUE}🚀 启动核心服务...${NC}"
    docker-compose up -d benefit-user-service benefit-product-service benefit-mall-gateway benefit-backend benefit-frontend benefit-admin
    
elif [ "$DEPLOY_DEV" = true ]; then
    echo -e "${BLUE}🚀 开发部署模式 - 启动开发环境...${NC}"
    
    # 启动基础设施服务
    echo -e "${BLUE}🚀 启动基础设施服务 (MySQL, Redis, Nacos)...${NC}"
    docker-compose up -d mysql redis nacos
    
    # 等待基础设施服务启动
    echo -e "${YELLOW}⏳ 等待基础设施服务启动（30秒）...${NC}"
    sleep 30
    
    # 启动开发服务
    echo -e "${BLUE}🚀 启动开发服务...${NC}"
    docker-compose up -d benefit-user-service benefit-mall-gateway benefit-backend benefit-frontend benefit-admin
fi

# 等待服务启动
echo -e "${YELLOW}⏳ 等待服务启动（30秒）...${NC}"
sleep 30

# 健康检查
echo -e "${YELLOW}🏥 微服务健康检查...${NC}"

# 检查微服务状态
check_service() {
    local service_name=$1
    local port=$2
    local url=$3
    
    if curl -s -f "$url" >/dev/null 2>&1; then
        echo -e "${GREEN}✅ $service_name 服务正常 (端口: $port)${NC}"
        return 0
    else
        echo -e "${RED}❌ $service_name 服务异常 (端口: $port)${NC}"
        return 1
    fi
}

# 检查各个服务
check_service "用户服务" "8081" "http://localhost:8081/actuator/health"
check_service "商品服务" "8082" "http://localhost:8082/actuator/health"
check_service "订单服务" "8083" "http://localhost:8083/actuator/health"
check_service "项目服务" "8084" "http://localhost:8084/actuator/health"
check_service "微信服务" "8085" "http://localhost:8085/actuator/health"
check_service "商城网关" "8080" "http://localhost:8080/mall-gateway/api/mall/health"
check_service "管理服务" "8086" "http://localhost:8086/api/admin/health"

# 输出访问信息
echo -e "\n${GREEN}🎉 微服务部署完成！${NC}"
echo -e "${GREEN}📌 访问地址：${NC}"
echo -e "${GREEN}  🏪 商城端 (H5): http://localhost:3000${NC}"
echo -e "${GREEN}  🖥️  管理端 (PC): http://localhost:3002${NC}"
echo -e "${GREEN}  🔗 商城API: http://localhost:8080/api${NC}"
echo -e "${GREEN}  🔗 管理API: http://localhost:8086/api${NC}"
echo -e "\n${BLUE}📊 微服务状态：${NC}"
echo -e "${BLUE}  👤 用户服务: http://localhost:8081${NC}"
echo -e "${BLUE}  📦 商品服务: http://localhost:8082${NC}"
echo -e "${BLUE}  🛒 订单服务: http://localhost:8083${NC}"
echo -e "${BLUE}  🎯 项目服务: http://localhost:8084${NC}"
echo -e "${BLUE}  💬 微信服务: http://localhost:8085${NC}"
echo -e "${BLUE}  🌐 商城网关: http://localhost:8080${NC}"
echo -e "${BLUE}  ⚙️  管理服务: http://localhost:8086${NC}"
echo -e "\n${YELLOW}💡 提示：${NC}"
echo -e "${YELLOW}  - 首次使用需在管理端创建福利项目和商品${NC}"
echo -e "${YELLOW}  - 查看服务日志: docker-compose logs -f [服务名]${NC}"
echo -e "${YELLOW}  - 停止所有服务: docker-compose down${NC}"

# 清理临时文件
rm -f .env