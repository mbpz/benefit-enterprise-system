# 🚀 MinIO 测试快速开始

## 一键运行测试

### Linux/macOS
```bash
cd benefit-shared
./run-minio-test.sh
```

### Windows
```cmd
cd benefit-shared
run-minio-test.bat
```

## 手动运行

### 1. 编译项目
```bash
mvn clean compile test-compile
```

### 2. 运行测试
```bash
mvn exec:java -Dexec.mainClass="com.company.benefit.shared.MinioTestRunner" -Dexec.classpathScope=test
```

## 测试内容

✅ **文件上传测试**
- 文本文件上传
- Base64 内容上传  
- 图片文件上传

✅ **文件操作测试**
- 文件下载
- 文件信息查询
- 预签名 URL 生成
- 文件删除

✅ **配置验证**
- MinIO 连接配置
- 环境变量读取
- 存储桶自动创建

## 配置说明

测试使用 `src/test/resources/minio-env.properties` 中的配置：

```properties
minio.endpoint=192.168.3.181
minio.port=9000
minio.access-key=EAEanxPN5lZ6aSt0MC8u
minio.secret-key=XawCSJzFCLJev8SZB2gRng96yG0xiWeK9bLlLM7e
minio.secure=false
minio.bucket-name=benefit
```

## 预期输出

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

... (更多测试输出)

=====================================
✅ 所有测试完成！
```

## 故障排除

如果测试失败，请检查：

1. **MinIO 服务器状态** - 确保服务器正在运行
2. **网络连接** - 确保可以访问 MinIO 服务器
3. **配置参数** - 验证访问密钥和端口配置
4. **存储桶权限** - 确保有创建存储桶的权限

## 成功标志

看到以下输出表示测试成功：
- ✅ 所有测试项目都显示成功
- 🔗 能够生成有效的访问 URL
- 📁 文件能够成功上传和下载
- 🗑️ 文件能够成功删除
