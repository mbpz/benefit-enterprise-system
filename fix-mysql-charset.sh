#!/bin/bash

# MySQL字符集修复脚本
# 解决中文注释显示乱码问题

echo "=========================================="
echo "MySQL字符集修复脚本 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "🔍 检查当前MySQL字符集配置..."
echo "----------------------------------------"

# 检查当前字符集配置
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SHOW VARIABLES LIKE 'character%';"

echo ""
echo "🔧 修复MySQL字符集配置..."
echo "----------------------------------------"

# 创建字符集修复SQL脚本
cat > /tmp/fix_charset.sql << 'EOF'
-- 设置客户端字符集
SET NAMES utf8mb4;

-- 设置会话字符集
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- 检查当前字符集
SHOW VARIABLES LIKE 'character%';

-- 显示数据库和表的字符集
SELECT 
    SCHEMA_NAME as '数据库名',
    DEFAULT_CHARACTER_SET_NAME as '字符集',
    DEFAULT_COLLATION_NAME as '排序规则'
FROM information_schema.SCHEMATA 
WHERE SCHEMA_NAME = 'benefit_system';

-- 显示表的字符集
SELECT 
    TABLE_NAME as '表名',
    TABLE_COLLATION as '排序规则'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'benefit_system' 
LIMIT 10;

-- 显示表注释（测试中文显示）
SELECT 
    TABLE_NAME as '表名',
    TABLE_COMMENT as '表注释'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'benefit_system' 
AND TABLE_COMMENT != ''
LIMIT 10;
EOF

echo "执行字符集修复..."
docker exec -i benefit-mysql mysql -u root -pRootPassword123! < /tmp/fix_charset.sql

echo ""
echo "🔧 更新MySQL配置文件..."
echo "----------------------------------------"

# 创建MySQL配置文件
cat > /tmp/mysql_charset.cnf << 'EOF'
[mysql]
default-character-set=utf8mb4

[client]
default-character-set=utf8mb4

[mysqld]
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
init-connect='SET NAMES utf8mb4'

[mysqldump]
default-character-set=utf8mb4
EOF

# 复制配置文件到容器
docker cp /tmp/mysql_charset.cnf benefit-mysql:/etc/mysql/conf.d/charset.cnf

echo ""
echo "🔄 重启MySQL服务以应用配置..."
echo "----------------------------------------"

# 重启MySQL容器
docker restart benefit-mysql

# 等待MySQL启动
echo "等待MySQL启动..."
sleep 30

# 检查MySQL是否启动成功
until docker exec benefit-mysql mysqladmin ping -h localhost -u root -pRootPassword123! --silent; do
    echo "等待MySQL启动..."
    sleep 5
done

echo ""
echo "✅ 验证修复结果..."
echo "----------------------------------------"

# 验证字符集配置
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SHOW VARIABLES LIKE 'character%';"

echo ""
echo "测试中文注释显示..."
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SET NAMES utf8mb4; SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA='benefit_system' AND TABLE_COMMENT != '' LIMIT 5;"

echo ""
echo "🔧 创建永久修复脚本..."
echo "----------------------------------------"

# 创建永久修复脚本
cat > fix-mysql-charset-permanent.sh << 'EOF'
#!/bin/bash
# 永久修复MySQL字符集问题

# 连接到MySQL并设置字符集
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "
SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;
"

echo "MySQL字符集已设置为utf8mb4"
EOF

chmod +x fix-mysql-charset-permanent.sh

echo ""
echo "✅ MySQL字符集修复完成!"
echo "----------------------------------------"
echo "修复内容:"
echo "1. 设置了MySQL客户端字符集为utf8mb4"
echo "2. 更新了MySQL配置文件"
echo "3. 重启了MySQL服务"
echo "4. 创建了永久修复脚本: fix-mysql-charset-permanent.sh"
echo ""
echo "使用方法:"
echo "  ./fix-mysql-charset-permanent.sh  # 每次连接前运行此脚本"
echo ""
echo "或者直接在连接时指定字符集:"
echo "  docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4"
echo ""
echo "=========================================="
echo "MySQL字符集修复完成 - $(date)"
echo "=========================================="
