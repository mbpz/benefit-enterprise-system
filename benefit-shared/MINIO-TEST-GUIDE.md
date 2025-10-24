# MinIO 文件上传测试指南

## 🎯 测试概述

本测试套件提供了完整的 MinIO 文件存储功能测试，包括文件上传、下载、删除、信息查询等功能。

## 📋 测试内容

### 1. 文件上传测试
- ✅ 文本文件上传（MultipartFile）
- ✅ Base64 内容上传
- ✅ 图片文件上传
- ✅ 文件类型验证
- ✅ 文件大小限制

### 2. 文件操作测试
- ✅ 文件下载
- ✅ 文件信息查询
- ✅ 预签名 URL 生成
- ✅ 文件删除
- ✅ 文件存在性检查

### 3. 配置测试
- ✅ MinIO 连接配置验证
- ✅ 环境变量读取
- ✅ 存储桶自动创建

## 🚀 运行测试

### 方法一：使用脚本运行（推荐）

#### Linux/macOS
```bash
cd benefit-shared
./run-minio-test.sh
```

#### Windows
```cmd
cd benefit-shared
run-minio-test.bat
```

### 方法二：使用 Maven 命令

```bash
# 编译项目
mvn clean compile test-compile

# 运行测试主类
mvn exec:java -Dexec.mainClass="com.company.benefit.shared.MinioTestRunner" -Dexec.classpathScope=test
```

### 方法三：使用 JUnit 测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=MinioServiceTest
```

## 📁 测试文件结构

```
benefit-shared/
├── src/test/
│   ├── java/com/company/benefit/shared/
│   │   ├── MinioTestRunner.java          # 可运行的测试主类
│   │   ├── service/MinioServiceTest.java # JUnit 测试类
│   │   └── config/TestConfig.java        # 测试配置
│   └── resources/
│       └── minio-env.properties         # MinIO 配置
├── run-minio-test.sh                     # Linux/macOS 运行脚本
├── run-minio-test.bat                    # Windows 运行脚本
└── MINIO-TEST-GUIDE.md                   # 本说明文档
```

## ⚙️ 配置说明

### 环境变量配置

测试使用 `src/test/resources/minio-env.properties` 文件中的配置：

```properties
# MinIO 服务器地址
minio.endpoint=192.168.3.181

# MinIO 服务器端口
minio.port=9000

# MinIO 访问密钥
minio.access-key=EAEanxPN5lZ6aSt0MC8u

# MinIO 秘密密钥
minio.secret-key=XawCSJzFCLJev8SZB2gRng96yG0xiWeK9bLlLM7e

# 是否使用 HTTPS
minio.secure=false

# 默认存储桶名称
minio.bucket-name=benefit
```

### 修改配置

如果需要修改配置，请编辑 `src/test/resources/minio-env.properties` 文件。

## 📊 测试输出示例

```
🚀 开始 MinIO 文件上传测试...
=====================================
📋 MinIO 配置信息:
   🌐 服务器地址: 192.168.3.181
   🔌 端口: 9000
   🔑 访问密钥: EAEanxPN5lZ6aSt0MC8u
   🔐 秘密密钥: ***已配置***
   🔒 使用HTTPS: false
   📦 存储桶名称: benefit
   🔗 服务器URL: http://192.168.3.181:9000

📝 测试1: 上传文本文件
   ✅ 上传成功
   📁 文件名: test.txt
   📏 文件大小: 89 bytes
   🔗 访问URL: http://192.168.3.181:9000/benefit/test-files/2024/01/15/uuid.txt

📄 测试2: 上传 Base64 文件
   ✅ 上传成功
   📁 文件名: base64-test.txt
   📏 文件大小: 45 bytes
   🔗 访问URL: http://192.168.3.181:9000/benefit/test-files/base64/2024/01/15/uuid.txt

🖼️  测试3: 上传图片文件
   ✅ 上传成功
   📁 文件名: test.png
   📏 文件大小: 68 bytes
   🔗 访问URL: http://192.168.3.181:9000/benefit/test-images/2024/01/15/uuid.png

📥 测试4: 文件下载
   📤 已上传文件: test-download/2024/01/15/uuid.txt
   ✅ 下载成功，内容一致
   📥 下载内容: 下载测试文件内容

📊 测试5: 获取文件信息
   📤 已上传文件: test-info/2024/01/15/uuid.txt
   ✅ 获取文件信息成功
   📁 文件名: uuid.txt
   📏 文件大小: 21 bytes
   📄 内容类型: text/plain
   📂 存储桶: benefit
   🔗 访问URL: http://192.168.3.181:9000/benefit/test-info/2024/01/15/uuid.txt

🔗 测试6: 生成预签名URL
   📤 已上传文件: test-presigned/2024/01/15/uuid.txt
   ✅ 生成预签名URL成功
   🔗 预签名URL: http://192.168.3.181:9000/benefit/test-presigned/2024/01/15/uuid.txt?X-Amz-Algorithm=...

🗑️  测试7: 文件删除
   📤 已上传文件: test-delete/2024/01/15/uuid.txt
   ✅ 文件存在，准备删除
   ✅ 文件删除成功
   ✅ 确认文件已删除

=====================================
✅ 所有测试完成！
```

## 🔧 故障排除

### 常见问题

1. **连接失败**
   - 检查 MinIO 服务器是否运行
   - 验证网络连接
   - 确认端口和地址配置正确

2. **认证失败**
   - 检查访问密钥和秘密密钥
   - 确认 MinIO 用户权限

3. **存储桶不存在**
   - 系统会自动创建存储桶
   - 检查存储桶名称配置

4. **文件上传失败**
   - 检查文件大小限制
   - 验证文件类型是否支持
   - 查看详细错误信息

### 调试模式

启用详细日志输出：

```bash
mvn exec:java -Dexec.mainClass="com.company.benefit.shared.MinioTestRunner" -Dexec.classpathScope=test -Dlogging.level.com.company.benefit.shared=DEBUG
```

## 📝 自定义测试

### 添加新的测试用例

1. 在 `MinioServiceTest.java` 中添加新的测试方法
2. 在 `MinioTestRunner.java` 中添加对应的测试调用
3. 运行测试验证功能

### 测试特定功能

```java
// 只测试文件上传
testUploadTextFile(minioService);

// 只测试文件下载
testDownloadFile(minioService);
```

## 🎯 测试覆盖

- ✅ 文件上传（多种方式）
- ✅ 文件下载
- ✅ 文件删除
- ✅ 文件信息查询
- ✅ 预签名 URL 生成
- ✅ 配置验证
- ✅ 错误处理
- ✅ 边界条件测试

## 📞 技术支持

如果遇到问题，请检查：

1. MinIO 服务器状态
2. 网络连接
3. 配置参数
4. 日志输出
5. 错误信息详情
