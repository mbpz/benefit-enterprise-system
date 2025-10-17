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
