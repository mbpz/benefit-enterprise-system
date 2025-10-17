#!/bin/bash

# 重新创建数据库脚本 - 解决中文注释乱码问题
# 确保中文注释正确显示

echo "=========================================="
echo "重新创建数据库脚本 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "⚠️  警告: 此操作将删除现有数据库并重新创建!"
echo "----------------------------------------"
read -p "确认继续? (y/N): " confirm

if [[ $confirm != [yY] ]]; then
    echo "操作已取消"
    exit 0
fi

echo ""
echo "🔧 开始重新创建数据库..."
echo "----------------------------------------"

# 1. 备份现有数据（如果需要）
echo "1. 备份现有数据..."
docker exec benefit-mysql mysqldump -u root -pRootPassword123! --default-character-set=utf8mb4 benefit_system > /tmp/benefit_system_backup.sql 2>/dev/null || echo "备份失败或数据库不存在"

# 2. 删除现有数据库
echo "2. 删除现有数据库..."
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "DROP DATABASE IF EXISTS benefit_system;"

# 3. 创建新的数据库（确保字符集正确）
echo "3. 创建新的数据库..."
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "CREATE DATABASE benefit_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 4. 设置客户端字符集并执行DDL
echo "4. 执行DDL脚本..."
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "
SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;
USE benefit_system;
"

# 5. 执行DDL文件
echo "5. 执行DDL文件..."
docker exec -i benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 < benefit-backend/sql/benefit_system_ddl.sql

# 6. 执行初始化数据
echo "6. 执行初始化数据..."
docker exec -i benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 < benefit-backend/sql/init_admin.sql
docker exec -i benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 < benefit-backend/sql/init_categories.sql

echo ""
echo "✅ 验证数据库创建结果..."
echo "----------------------------------------"

# 验证字符集
echo "数据库字符集:"
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SELECT SCHEMA_NAME, DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'benefit_system';"

echo ""
echo "表字符集:"
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'benefit_system' LIMIT 5;"

echo ""
echo "测试中文注释显示:"
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'benefit_system' AND TABLE_COMMENT != '' LIMIT 5;"

echo ""
echo "测试字段注释显示:"
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SELECT TABLE_NAME, COLUMN_NAME, COLUMN_COMMENT FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'benefit_system' AND COLUMN_COMMENT != '' LIMIT 5;"

echo ""
echo "🔧 创建MySQL连接脚本..."
echo "----------------------------------------"

# 创建正确的MySQL连接脚本
cat > connect-mysql.sh << 'EOF'
#!/bin/bash
# 正确的MySQL连接脚本 - 支持中文显示

echo "连接到MySQL数据库..."
docker exec -it benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4

# 连接后自动设置字符集
echo "SET NAMES utf8mb4;" | docker exec -i benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4
EOF

chmod +x connect-mysql.sh

echo ""
echo "✅ 数据库重新创建完成!"
echo "----------------------------------------"
echo "修复内容:"
echo "1. 删除了旧的数据库"
echo "2. 使用正确的字符集重新创建数据库"
echo "3. 重新执行了DDL脚本"
echo "4. 重新插入了初始化数据"
echo "5. 创建了正确的连接脚本: connect-mysql.sh"
echo ""
echo "使用方法:"
echo "  ./connect-mysql.sh  # 使用正确的字符集连接MySQL"
echo ""
echo "或者直接使用:"
echo "  docker exec -it benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4"
echo ""
echo "=========================================="
echo "数据库重新创建完成 - $(date)"
echo "=========================================="
