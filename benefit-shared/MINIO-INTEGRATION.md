# MinIO 对象存储集成说明

## 概述

本模块集成了 MinIO 对象存储服务，提供文件上传、下载、删除等功能。所有配置都从环境变量中读取，支持灵活的部署配置。

## 功能特性

- ✅ 文件上传（支持 MultipartFile 和 Base64）
- ✅ 文件下载
- ✅ 文件删除
- ✅ 文件信息查询
- ✅ 预签名 URL 生成
- ✅ 文件类型验证
- ✅ 文件大小限制
- ✅ 自动存储桶创建
- ✅ 按日期分类存储
- ✅ Dubbo 服务接口

## 环境变量配置

### 必需配置

```properties
# MinIO 服务器地址
minio.endpoint=localhost

# MinIO 服务器端口
minio.port=9000

# MinIO 访问密钥
minio.access-key=minioadmin

# MinIO 秘密密钥
minio.secret-key=minioadmin
```

### 可选配置

```properties
# 是否使用 HTTPS（默认 false）
minio.secure=false

# 默认存储桶名称（默认 benefit-files）
minio.bucket-name=benefit-files
```

## 使用方法

### 1. 在服务中注入 MinioService

```java
@Autowired
private MinioService minioService;
```

### 2. 上传文件

```java
// 通过 MultipartFile 上传
MultipartFile file = ...;
MinioUploadResponse response = minioService.uploadFile(file, "images");

// 通过 Base64 内容上传
MinioUploadRequest request = new MinioUploadRequest();
request.setFileContent(base64Content);
request.setFileName("test.jpg");
request.setContentType("image/jpeg");
MinioUploadResponse response = minioService.uploadFile(request);
```

### 3. 下载文件

```java
InputStream inputStream = minioService.downloadFile("images/2024/01/15/uuid.jpg");
```

### 4. 删除文件

```java
boolean success = minioService.deleteFile("images/2024/01/15/uuid.jpg");
```

### 5. 获取文件信息

```java
MinioFileInfo fileInfo = minioService.getFileInfo("images/2024/01/15/uuid.jpg");
```

### 6. 生成预签名 URL

```java
String presignedUrl = minioService.generatePresignedUrl("images/2024/01/15/uuid.jpg", 60);
```

## 支持的文件类型

### 图片文件
- JPEG (.jpg, .jpeg)
- PNG (.png)
- GIF (.gif)
- BMP (.bmp)
- WebP (.webp)

### 文档文件
- PDF (.pdf)
- Word (.doc, .docx)
- Excel (.xls, .xlsx)
- 文本 (.txt)
- CSV (.csv)

### 视频文件
- MP4 (.mp4)
- AVI (.avi)
- MOV (.mov)
- WMV (.wmv)
- FLV (.flv)

## 文件大小限制

- 图片文件：最大 10MB
- 文档文件：最大 50MB
- 视频文件：最大 500MB

## 存储路径规则

文件按以下规则自动分类存储：

```
{category}/{year}/{month}/{day}/{unique-filename}
```

例如：
- 图片：`images/2024/01/15/uuid.jpg`
- 文档：`documents/2024/01/15/uuid.pdf`
- 视频：`videos/2024/01/15/uuid.mp4`

## Dubbo 服务接口

通过 `MinioDubboService` 接口，其他服务可以远程调用文件存储功能：

```java
@Reference
private MinioDubboService minioDubboService;

// 上传图片
MinioUploadResponse response = minioDubboService.uploadImage(file, "user-avatars");

// 上传文档
MinioUploadResponse response = minioDubboService.uploadDocument(file, "contracts");

// 上传视频
MinioUploadResponse response = minioDubboService.uploadVideo(file, "tutorials");
```

## 错误处理

所有操作都包含完善的错误处理机制：

- 文件类型验证失败
- 文件大小超限
- 网络连接异常
- 存储桶不存在
- 文件不存在

## 部署注意事项

1. 确保 MinIO 服务器正常运行
2. 配置正确的环境变量
3. 确保网络连通性
4. 设置适当的文件大小限制
5. 定期清理过期文件

## 安全建议

1. 使用强密码作为访问密钥
2. 启用 HTTPS 传输
3. 设置适当的访问权限
4. 定期轮换访问密钥
5. 监控文件访问日志
