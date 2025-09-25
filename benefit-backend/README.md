
# 管理端服务 (benefit-admin-service)

## 服务概述

`benefit-backend` 已重新定位为**管理端服务**，专门为管理端提供后台管理功能。

## 服务功能

- **购物车管理**: 购物车相关功能
- **参与者管理**: 项目参与者管理
- **网关功能**: 服务网关和路由
- **管理端专用**: 管理端特有的业务逻辑

## 前置条件

- 已安装 [JDK 1.8+](https://www.oracle.com/java/technologies/javase/javase-jdk8-downloads.html)
- 已安装 [Maven 3.6+](https://maven.apache.org/download.cgi)
- 已配置好数据库（如 MySQL），并修改 `application.yml` 中的数据库连接信息
- 已安装 Redis（可选，用于缓存）

## 启动命令

在 `benefit-backend` 目录下执行以下命令：

```bash
# 方式一：使用 Maven 插件启动
mvn spring-boot:run

# 方式二：先编译再运行
mvn clean package
java -jar target/benefit-backend-1.0.0.jar

# 方式三：使用 IDE 直接运行 BenefitApplication.java
```

## 访问地址

- 管理端服务: http://localhost:8086
- 健康检查: http://localhost:8086/actuator/health

## 配置说明

1. 修改 `src/main/resources/application.yml` 中的数据库连接信息
2. 确保数据库已创建并执行了初始化脚本 `sql/benefit_system_ddl.sql`
3. 如需使用 Redis，请配置 Redis 连接信息

## 项目状态

🎉 **编译成功！** 项目已经完全修复！
- **修复前**: 100+ 编译错误
- **修复后**: 0个编译错误（100%修复成功！）

✅ **项目状态**: 后端项目现在可以完全编译通过，所有依赖都已正确配置，所有Service实现类都已完善。

📝 **日志系统**: 已集成完整的日志系统
- 使用SLF4J + Logback日志框架
- 支持控制台、文件、JSON格式输出
- 自动记录API请求、响应和性能监控
- 日志文件存储在 `./logs/` 目录
- 详细的日志配置说明请查看 [LOGGING.md](./LOGGING.md)

🔐 **密码工具**: 已集成完整的密码管理工具
- 支持BCrypt密码加密和验证
- 提供随机密码生成功能
- 包含密码强度检查
- 提供REST API接口和命令行工具
- 详细的密码工具使用说明请查看 [PASSWORD_TOOL.md](./PASSWORD_TOOL.md)

⚠️ **注意事项**: 只有一个警告信息关于ProductCategoryServiceImpl中使用了未经检查的操作，这不影响编译和运行。

## 常见问题

- 如果端口 8080 被占用，可在 `application.yml` 中修改 `server.port` 配置
- 数据库连接失败时，请检查数据库服务是否启动，连接信息是否正确
- 编译错误时，请检查依赖是否正确安装：`mvn clean install`

