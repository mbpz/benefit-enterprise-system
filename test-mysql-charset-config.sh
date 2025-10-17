#!/bin/bash

# MySQL字符集配置测试脚本
# 验证MySQL是否正确配置了utf8mb4字符集

echo "=========================================="
echo "MySQL字符集配置测试 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "🔍 检查MySQL字符集配置..."
echo "----------------------------------------"

# 1. 检查服务器字符集配置
echo "1. 服务器字符集配置:"
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SHOW VARIABLES LIKE 'character%';"

echo ""
echo "2. 数据库字符集配置:"
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SELECT SCHEMA_NAME, DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'benefit_system';"

echo ""
echo "3. 表字符集配置:"
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'benefit_system' LIMIT 5;"

echo ""
echo "4. 测试中文注释显示:"
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'benefit_system' AND TABLE_COMMENT != '' LIMIT 5;"

echo ""
echo "5. 测试中文数据插入和查询:"
# 创建测试表
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "
USE benefit_system;
CREATE TABLE IF NOT EXISTS charset_test (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) COMMENT '测试名称',
    description TEXT COMMENT '测试描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字符集测试表';

INSERT INTO charset_test (name, description) VALUES ('测试商品', '这是一个测试商品的中文描述');
SELECT * FROM charset_test;
DROP TABLE charset_test;
"

echo ""
echo "6. 检查MySQL配置文件:"
if docker exec benefit-mysql test -f /etc/mysql/conf.d/my.cnf; then
    echo -e "${GREEN}✅ MySQL配置文件存在${NC}"
    echo "配置文件内容:"
    docker exec benefit-mysql cat /etc/mysql/conf.d/my.cnf | head -20
else
    echo -e "${YELLOW}⚠️  MySQL配置文件不存在${NC}"
fi

echo ""
echo "📊 配置验证结果:"
echo "----------------------------------------"

# 验证字符集配置
character_set_server=$(docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SHOW VARIABLES LIKE 'character_set_server';" | grep character_set_server | awk '{print $2}')
collation_server=$(docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SHOW VARIABLES LIKE 'collation_server';" | grep collation_server | awk '{print $2}')

if [ "$character_set_server" = "utf8mb4" ]; then
    echo -e "${GREEN}✅ 服务器字符集: $character_set_server${NC}"
else
    echo -e "${RED}❌ 服务器字符集: $character_set_server (应该是utf8mb4)${NC}"
fi

if [ "$collation_server" = "utf8mb4_unicode_ci" ]; then
    echo -e "${GREEN}✅ 服务器排序规则: $collation_server${NC}"
else
    echo -e "${RED}❌ 服务器排序规则: $collation_server (应该是utf8mb4_unicode_ci)${NC}"
fi

# 验证数据库字符集
db_charset=$(docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SELECT DEFAULT_CHARACTER_SET_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'benefit_system';" | tail -1)
if [ "$db_charset" = "utf8mb4" ]; then
    echo -e "${GREEN}✅ 数据库字符集: $db_charset${NC}"
else
    echo -e "${RED}❌ 数据库字符集: $db_charset (应该是utf8mb4)${NC}"
fi

echo ""
echo "💡 配置建议:"
echo "----------------------------------------"
echo "1. 确保所有连接都使用 --default-character-set=utf8mb4 参数"
echo "2. 应用连接字符串应包含 characterEncoding=utf8mb4"
echo "3. 定期检查字符集配置是否正确"
echo "4. 使用提供的连接脚本确保正确的字符集设置"

echo ""
echo "=========================================="
echo "MySQL字符集配置测试完成 - $(date)"
echo "=========================================="
