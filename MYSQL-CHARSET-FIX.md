# MySQL中文注释乱码问题解决方案

## 问题描述
Docker中的MySQL数据库`benefit_system`的中文注释显示为乱码，如：
- `ç®¡çå'˜ç"¨æˆ·è¡¨` 应该是 `管理员用户表`
- `ç¦åˆ©é¡¹ç›®è¡¨` 应该是 `福利项目表`

## 问题根因
1. **客户端字符集不匹配**: MySQL客户端默认使用`latin1`字符集，而数据库使用`utf8mb4`
2. **历史数据问题**: 数据库在创建时可能使用了错误的字符集，导致中文注释被错误编码

## 解决方案

### 1. 重新创建数据库（推荐）
使用提供的脚本重新创建数据库，确保中文注释正确存储：

```bash
./recreate-database-with-chinese.sh
```

### 2. 正确的MySQL连接方式
使用正确的字符集参数连接MySQL：

```bash
# 方法1: 使用连接脚本
./connect-mysql.sh

# 方法2: 直接连接
docker exec -it benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4

# 方法3: 连接后设置字符集
docker exec benefit-mysql mysql -u root -pRootPassword123! -e "SET NAMES utf8mb4;"
```

### 3. 验证修复结果
检查中文注释是否正确显示：

```bash
# 查看表注释
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "
SELECT TABLE_NAME, TABLE_COMMENT 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA='benefit_system' AND TABLE_COMMENT != '';"

# 查看字段注释
docker exec benefit-mysql mysql -u root -pRootPassword123! --default-character-set=utf8mb4 -e "
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_COMMENT 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA='benefit_system' AND COLUMN_COMMENT != '';"
```

## 修复后的效果

### 表注释正确显示：
- `benefit_project` → `福利项目表`
- `cart` → `购物车表`
- `order` → `订单表`
- `order_item` → `订单商品明细表`
- `participant` → `参与员工表`
- `product` → `商品表`
- `product_category` → `商品分类表`
- `project_product` → `福利项目商品关联表`
- `user_address` → `用户地址表`

### 字段注释正确显示：
- `id` → `主键ID`
- `project_name` → `项目名称`
- `description` → `项目描述`
- `status` → `状态: 0-下线, 1-上线, 2-已结束`
- `created_at` → `创建时间`
- `updated_at` → `更新时间`

## 预防措施

### 1. 应用连接配置
在应用连接MySQL时，确保使用正确的字符集：

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://mysql:3306/benefit_system?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai
```

### 2. Docker Compose配置
确保MySQL容器使用正确的字符集：

```yaml
mysql:
  image: mysql:8.0
  environment:
    MYSQL_ROOT_PASSWORD: RootPassword123!
    MYSQL_DATABASE: benefit_system
  command: --default-authentication-plugin=mysql_native_password --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
```

### 3. 数据库创建脚本
确保DDL脚本使用正确的字符集：

```sql
CREATE DATABASE IF NOT EXISTS benefit_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE benefit_system;

CREATE TABLE `benefit_project` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  -- ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='福利项目表';
```

## 相关脚本

- `recreate-database-with-chinese.sh` - 重新创建数据库脚本
- `connect-mysql.sh` - 正确的MySQL连接脚本
- `fix-mysql-charset.sh` - 字符集修复脚本

## 注意事项

1. **数据备份**: 重新创建数据库会删除现有数据，请确保已备份重要数据
2. **服务重启**: 数据库重新创建后，相关微服务需要重启以重新连接
3. **字符集一致性**: 确保所有连接都使用`utf8mb4`字符集
4. **应用配置**: 更新应用配置文件中的数据库连接字符串

## 验证步骤

1. 运行重新创建脚本
2. 使用正确的字符集连接MySQL
3. 检查表注释和字段注释是否正确显示
4. 重启相关微服务
5. 测试应用功能是否正常
