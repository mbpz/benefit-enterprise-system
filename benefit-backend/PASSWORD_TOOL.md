# 密码工具使用说明

## 概述

benefit-backend项目现在包含了一个完整的密码管理工具，提供密码加密、验证、生成和强度检查等功能。

## 工具类

### PasswordUtil.java

核心密码工具类，提供以下功能：

- **密码加密**: 使用BCrypt算法加密密码
- **密码验证**: 验证明文密码与加密密码是否匹配
- **随机密码生成**: 生成指定长度和复杂度的随机密码
- **密码强度检查**: 评估密码的安全强度

### PasswordController.java

REST API控制器，提供HTTP接口：

- `POST /api/password/encode` - 加密密码
- `POST /api/password/verify` - 验证密码
- `POST /api/password/generate` - 生成随机密码
- `POST /api/password/strength` - 检查密码强度
- `POST /api/password/batch-encode` - 批量加密密码

### PasswordGenerator.java

命令行工具，用于快速生成密码哈希。

## 使用方法

### 1. 编程方式使用

```java
import com.company.benefit.util.PasswordUtil;

// 加密密码
String rawPassword = "admin123";
String encodedPassword = PasswordUtil.encode(rawPassword);

// 验证密码
boolean matches = PasswordUtil.matches(rawPassword, encodedPassword);

// 生成随机密码
String randomPassword = PasswordUtil.generatePassword(12, true);

// 检查密码强度
PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(rawPassword);
```

### 2. API接口使用

#### 加密密码
```bash
curl -X POST http://localhost:8080/api/password/encode \
  -H "Content-Type: application/json" \
  -d '{"password":"admin123"}'
```

#### 验证密码
```bash
curl -X POST http://localhost:8080/api/password/verify \
  -H "Content-Type: application/json" \
  -d '{"rawPassword":"admin123","encodedPassword":"$2a$10$..."}'
```

#### 生成随机密码
```bash
curl -X POST http://localhost:8080/api/password/generate \
  -H "Content-Type: application/json" \
  -d '{"length":12,"includeSpecialChars":true}'
```

#### 检查密码强度
```bash
curl -X POST http://localhost:8080/api/password/strength \
  -H "Content-Type: application/json" \
  -d '{"password":"admin123"}'
```

### 3. 命令行工具使用

```bash
# 编译并运行
cd benefit-backend
mvn compile
java -cp target/classes:$(find ~/.m2/repository -name '*.jar' | tr '\n' ':') com.company.benefit.util.PasswordGenerator

# 加密指定密码
java -cp target/classes:$(find ~/.m2/repository -name '*.jar' | tr '\n' ':') com.company.benefit.util.PasswordGenerator encode admin123

# 生成随机密码
java -cp target/classes:$(find ~/.m2/repository -name '*.jar' | tr '\n' ':') com.company.benefit.util.PasswordGenerator generate 12

# 生成管理员密码
java -cp target/classes:$(find ~/.m2/repository -name '*.jar' | tr '\n' ':') com.company.benefit.util.PasswordGenerator admin
```

## 密码强度等级

- **弱 (WEAK)**: 长度不足或字符类型单一
- **中等 (MEDIUM)**: 包含多种字符类型，长度适中
- **强 (STRONG)**: 包含大小写字母、数字，长度足够
- **非常强 (VERY_STRONG)**: 包含特殊字符，长度和复杂度都很高

## 实际应用示例

### 设置管理员密码

1. 使用命令行工具生成密码哈希：
```bash
java -cp target/classes:$(find ~/.m2/repository -name '*.jar' | tr '\n' ':') com.company.benefit.util.PasswordGenerator admin
```

2. 复制生成的SQL语句并执行：
```sql
UPDATE admin_user SET password = '$2a$10$...' WHERE username = 'admin';
```

3. 使用新密码登录：
```bash
curl -X POST http://localhost:8080/api/auth/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 批量生成密码

```bash
curl -X POST http://localhost:8080/api/password/batch-encode \
  -H "Content-Type: application/json" \
  -d '{"passwords":["admin123","user123","test123"]}'
```

## 安全建议

1. **密码长度**: 建议至少8位，推荐12位以上
2. **字符复杂度**: 包含大小写字母、数字和特殊字符
3. **定期更换**: 定期更换密码，特别是管理员密码
4. **安全存储**: 永远不要存储明文密码
5. **传输安全**: 使用HTTPS传输密码

## 技术细节

- **加密算法**: BCrypt with cost factor 10
- **随机数生成**: 使用SecureRandom确保安全性
- **密码生成**: 确保包含多种字符类型
- **强度评估**: 基于长度、字符类型和复杂度的综合评估

## 故障排除

### 常见问题

1. **密码验证失败**: 检查BCrypt哈希格式是否正确
2. **API 404错误**: 确保后端服务正在运行
3. **编译错误**: 检查依赖是否正确安装

### 调试方法

1. 查看日志文件：`logs/benefit-backend.log`
2. 使用API验证密码：`/api/password/verify`
3. 检查数据库中的密码哈希格式

## 更新日志

- **v1.0.0**: 初始版本，包含基本密码管理功能
- 支持BCrypt加密和验证
- 提供REST API接口
- 包含命令行工具
- 支持密码强度检查
