#!/bin/bash
set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}🚀 企业福利系统一键部署脚本${NC}"
echo -e "${YELLOW}📋 系统环境检查${NC}"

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
echo -e "${YELLOW}🔍 检查项目结构...${NC}"
REQUIRED_DIRS=("benefit-backend" "benefit-frontend" "benefit-admin")
for dir in "${REQUIRED_DIRS[@]}"; do
    if [ ! -d "$dir" ]; then
        echo -e "${RED}❌ 缺少目录: $dir${NC}"
        exit 1
    fi
done

# 检查关键文件
echo -e "${YELLOW}📄 检查关键配置文件...${NC}"
CONFIG_FILES=(
    "docker-compose.yml"
    "benefit-backend/Dockerfile"
    "benefit-frontend/Dockerfile"
    "benefit-frontend/nginx.conf"
    "benefit-admin/Dockerfile"
    "benefit-admin/nginx.conf"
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

# 提示输入微信配置
echo -e "\n${YELLOW}🔐 请输入微信配置信息（可选）：${NC}"
read -p "公众号AppID (回车跳过): " WECHAT_MP_APPID
read -p "公众号AppSecret (回车跳过): " WECHAT_MP_APPSECRET
read -p "微信支付商户号 (回车跳过): " WECHAT_MCH_ID
read -p "微信支付API密钥 (回车跳过): " WECHAT_PAY_KEY

# 创建临时.env文件
cat > .env << EOF
WECHAT_MP_APPID=${WECHAT_MP_APPID:-your_appid}
WECHAT_MP_APPSECRET=${WECHAT_MP_APPSECRET:-your_secret}
WECHAT_MCH_ID=${WECHAT_MCH_ID:-your_mchid}
WECHAT_PAY_KEY=${WECHAT_PAY_KEY:-your_pay_key}
EOF

echo -e "\n${YELLOW}📦 开始构建并启动服务...${NC}"

# 启动Docker容器
docker-compose up -d

# 等待服务启动
echo -e "${YELLOW}⏳ 等待服务启动（30秒）...${NC}"
sleep 30

# 健康检查
echo -e "${YELLOW}🏥 健康检查...${NC}"
BACKEND_HEALTH=$(curl -s http://localhost:8080/actuator/health | grep -o '"status":"UP"' || true)
FRONTEND_HEALTH=$(curl -s http://localhost/health || true)
ADMIN_HEALTH=$(curl -s http://localhost:3001/health || true)

# 输出访问信息
echo -e "\n${GREEN}🎉 部署完成！${NC}"
echo -e "${GREEN}📌 访问地址：${NC}"
echo -e "${GREEN}  H5用户端: http://localhost${NC}"
echo -e "${GREEN}  PC管理端: http://localhost:3001${NC}"
echo -e "${GREEN}  后端API: http://localhost:8080${NC}"
echo -e "\n${YELLOW}💡 提示：首次使用需在PC管理端创建福利项目和商品${NC}"

# 清理临时文件
rm -f .env