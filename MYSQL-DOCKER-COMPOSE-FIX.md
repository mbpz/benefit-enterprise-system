# MySQL Docker Compose 字符集配置修复

## 问题描述
需要修复docker-compose.yml中的MySQL配置，确保下次启动时默认使用utf8mb4字符集，避免中文注释乱码问题。

## 修复内容

### 1. 更新docker-compose.yml配置

#### 添加环境变量：
```yaml
environment:
  MYSQL_ROOT_PASSWORD: RootPassword123!
  MYSQL_DATABASE: benefit_system
  MYSQL_USER: benefit_user
  MYSQL_PASSWORD: benefit_pass
  # 字符集环境变量
  MYSQL_CHARSET: utf8mb4
  MYSQL_COLLATION: utf8mb4_unicode_ci
```

#### 更新启动命令：
```yaml
command: >
  --default-authentication-plugin=mysql_native_password
  --character-set-server=utf8mb4
  --collation-server=utf8mb4_unicode_ci
  --init-connect='SET NAMES utf8mb4'
  --skip-character-set-client-handshake
  --explicit_defaults_for_timestamp=true
  --sql_mode=STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO
```

#### 添加配置文件挂载：
```yaml
volumes:
  - mysql_data:/var/lib/mysql
  - ./benefit-backend/sql:/docker-entrypoint-initdb.d
  - ./mysql/my.cnf:/etc/mysql/conf.d/my.cnf:ro  # MySQL配置文件
```

### 2. 创建MySQL配置文件

创建了 `mysql/my.cnf` 配置文件，包含：

```ini
[mysql]
default-character-set=utf8mb4

[client]
default-character-set=utf8mb4

[mysqld]
# 字符集设置
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
init-connect='SET NAMES utf8mb4'

# 跳过客户端字符集握手，强制使用服务器字符集
skip-character-set-client-handshake

# 时区设置
default-time-zone='+8:00'

# 连接设置
max_connections=1000
max_connect_errors=1000

# 缓冲区设置
innodb_buffer_pool_size=256M
innodb_log_file_size=64M
innodb_log_buffer_size=16M

# 查询缓存
query_cache_type=1
query_cache_size=32M

# 慢查询日志
slow_query_log=1
slow_query_log_file=/var/log/mysql/slow.log
long_query_time=2

# 错误日志
log-error=/var/log/mysql/error.log

# 二进制日志
log-bin=mysql-bin
binlog_format=ROW
expire_logs_days=7

# 安全设置
explicit_defaults_for_timestamp=true
sql_mode=STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO

[mysqldump]
default-character-set=utf8mb4

[mysqlimport]
default-character-set=utf8mb4
```

## 关键配置说明

### 字符集相关参数：
- `--character-set-server=utf8mb4`: 设置服务器字符集
- `--collation-server=utf8mb4_unicode_ci`: 设置排序规则
- `--init-connect='SET NAMES utf8mb4'`: 连接时自动设置字符集
- `--skip-character-set-client-handshake`: 跳过客户端字符集握手

### 性能优化参数：
- `innodb_buffer_pool_size=256M`: InnoDB缓冲池大小
- `query_cache_size=32M`: 查询缓存大小
- `max_connections=1000`: 最大连接数

### 安全参数：
- `explicit_defaults_for_timestamp=true`: 显式时间戳默认值
- `sql_mode=STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO`: 严格SQL模式

## 验证结果

### 当前配置状态：
- ✅ 服务器字符集: utf8mb4
- ✅ 服务器排序规则: utf8mb4_unicode_ci
- ✅ 数据库字符集: utf8mb4
- ✅ 中文注释正确显示
- ✅ 中文数据插入和查询正常

### 测试结果：
```
TABLE_NAME      TABLE_COMMENT
benefit_project 福利项目表
cart            购物车表
order           订单表
order_item      订单商品明细表
participant     参与员工表
```

## 提供的工具脚本

1. **`test-mysql-charset-config.sh`** - 测试MySQL字符集配置
2. **`restart-mysql-with-charset.sh`** - 重启MySQL并应用新配置
3. **`connect-mysql.sh`** - 正确的MySQL连接脚本
4. **`recreate-database-with-chinese.sh`** - 重新创建数据库脚本

## 使用方法

### 1. 测试当前配置：
```bash
./test-mysql-charset-config.sh
```

### 2. 重启MySQL应用新配置：
```bash
./restart-mysql-with-charset.sh
```

### 3. 连接MySQL：
```bash
./connect-mysql.sh
```

### 4. 验证中文显示：
```bash
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA='benefit_system' AND TABLE_COMMENT != '';"
```

## 预防措施

### 1. 应用连接配置
确保应用连接字符串包含正确的字符集：

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://mysql:3306/benefit_system?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai
```

### 2. 容器启动顺序
确保MySQL在其他服务之前启动：

```yaml
depends_on:
  mysql:
    condition: service_healthy
```

### 3. 健康检查
MySQL健康检查确保服务正常：

```yaml
healthcheck:
  test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-u", "root", "-p${MYSQL_ROOT_PASSWORD}"]
  timeout: 20s
  retries: 10
```

## 注意事项

1. **数据备份**: 重启MySQL前请备份重要数据
2. **服务依赖**: 重启MySQL后需要重启相关微服务
3. **配置持久化**: 配置文件已挂载，重启容器后配置仍然有效
4. **字符集一致性**: 确保所有连接都使用utf8mb4字符集

## 故障排除

### 如果中文仍然显示乱码：
1. 检查应用连接字符串是否包含`characterEncoding=utf8mb4`
2. 重启相关微服务
3. 使用`--default-character-set=utf8mb4`参数连接MySQL
4. 运行`./test-mysql-charset-config.sh`验证配置

### 如果MySQL启动失败：
1. 检查配置文件语法是否正确
2. 查看MySQL日志：`docker logs benefit-mysql`
3. 检查端口是否被占用
4. 验证Docker卷挂载是否正确
