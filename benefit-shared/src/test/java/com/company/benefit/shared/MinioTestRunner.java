package com.company.benefit.shared;

import com.company.benefit.shared.config.MinioConfig;
import com.company.benefit.shared.config.TestMinioConfig;
import com.company.benefit.shared.dto.MinioFileInfo;
import com.company.benefit.shared.dto.MinioUploadRequest;
import com.company.benefit.shared.dto.MinioUploadResponse;
import com.company.benefit.shared.service.MinioService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * MinIO 测试运行器
 * 可以直接运行此类的 main 方法进行测试
 */
public class MinioTestRunner {

    public static void main(String[] args) {
        System.out.println("🚀 开始 MinIO 文件上传测试...");
        System.out.println("=====================================");
        
        AnnotationConfigApplicationContext context = null;
        try {
            // 创建 Spring 上下文
            context = new AnnotationConfigApplicationContext();
            context.register(TestMinioConfig.class, MinioConfig.class, MinioService.class);
            context.refresh();
            
            // 获取服务实例
            MinioService minioService = context.getBean(MinioService.class);
            MinioConfig minioConfig = context.getBean(MinioConfig.class);
            
            // 显示配置信息
            displayConfiguration(minioConfig);
            
            // 执行测试
            runTests(minioService);
            
            System.out.println("=====================================");
            System.out.println("✅ 所有测试完成！");
            
        } catch (Exception e) {
            System.err.println("❌ 测试执行失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }
    
    /**
     * 显示配置信息
     */
    private static void displayConfiguration(MinioConfig config) {
        System.out.println("📋 MinIO 配置信息:");
        System.out.println("   🌐 服务器地址: " + config.getEndpoint());
        System.out.println("   🔌 端口: " + config.getPort());
        System.out.println("   🔑 访问密钥: " + config.getAccessKey());
        System.out.println("   🔐 秘密密钥: " + (config.getSecretKey() != null ? "***已配置***" : "未配置"));
        System.out.println("   🔒 使用HTTPS: " + config.getSecure());
        System.out.println("   📦 存储桶名称: " + config.getBucketName());
        System.out.println("   🔗 服务器URL: " + config.getServerUrl());
        System.out.println();
    }
    
    /**
     * 运行所有测试
     */
    private static void runTests(MinioService minioService) {
        // 测试1: 上传文本文件
        testUploadTextFile(minioService);
        
        // 测试2: 上传 Base64 文件
        testUploadBase64File(minioService);
        
        // 测试3: 上传图片文件
        testUploadImageFile(minioService);
        
        // 测试4: 文件下载
        testDownloadFile(minioService);
        
        // 测试5: 获取文件信息
        testGetFileInfo(minioService);
        
        // 测试6: 生成预签名URL
        testGeneratePresignedUrl(minioService);
        
        // 测试7: 文件删除
        testDeleteFile(minioService);
    }
    
    /**
     * 测试上传文本文件
     */
    private static void testUploadTextFile(MinioService minioService) {
        System.out.println("📝 测试1: 上传文本文件");
        
        try {
            String content = "这是一个测试文件内容\n包含中文和英文\nTest file content with Chinese and English";
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            
            MultipartFile file = new MockMultipartFile(
                "test-file",
                "test.txt",
                "text/plain",
                contentBytes
            );
            
            MinioUploadResponse response = minioService.uploadFile(file, "test-files");
            
            if (response.getSuccess()) {
                System.out.println("   ✅ 上传成功");
                System.out.println("   📁 文件名: " + response.getFileInfo().getFileName());
                System.out.println("   📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
                System.out.println("   🔗 访问URL: " + response.getAccessUrl());
            } else {
                System.out.println("   ❌ 上传失败: " + response.getErrorMessage());
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试上传 Base64 文件
     */
    private static void testUploadBase64File(MinioService minioService) {
        System.out.println("📄 测试2: 上传 Base64 文件");
        
        try {
            String content = "这是一个 Base64 测试文件\nBase64 test file content";
            String base64Content = Base64.getEncoder().encodeToString(content.getBytes(StandardCharsets.UTF_8));
            
            MinioUploadRequest request = new MinioUploadRequest();
            request.setFileContent(base64Content);
            request.setFileName("base64-test.txt");
            request.setContentType("text/plain");
            request.setFilePath("test-files/base64");
            
            MinioUploadResponse response = minioService.uploadFile(request);
            
            if (response.getSuccess()) {
                System.out.println("   ✅ 上传成功");
                System.out.println("   📁 文件名: " + response.getFileInfo().getFileName());
                System.out.println("   📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
                System.out.println("   🔗 访问URL: " + response.getAccessUrl());
            } else {
                System.out.println("   ❌ 上传失败: " + response.getErrorMessage());
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试上传图片文件
     */
    private static void testUploadImageFile(MinioService minioService) {
        System.out.println("🖼️  测试3: 上传图片文件");
        
        try {
            // 创建一个简单的 PNG 图片数据（1x1 像素的透明 PNG）
            byte[] pngData = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg=="
            );
            
            MultipartFile file = new MockMultipartFile(
                "test-image",
                "test.png",
                "image/png",
                pngData
            );
            
            MinioUploadResponse response = minioService.uploadFile(file, "test-images");
            
            if (response.getSuccess()) {
                System.out.println("   ✅ 上传成功");
                System.out.println("   📁 文件名: " + response.getFileInfo().getFileName());
                System.out.println("   📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
                System.out.println("   🔗 访问URL: " + response.getAccessUrl());
            } else {
                System.out.println("   ❌ 上传失败: " + response.getErrorMessage());
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试文件下载
     */
    private static void testDownloadFile(MinioService minioService) {
        System.out.println("📥 测试4: 文件下载");
        
        try {
            // 先上传一个文件
            String content = "下载测试文件内容";
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            
            MultipartFile file = new MockMultipartFile(
                "download-test",
                "download-test.txt",
                "text/plain",
                contentBytes
            );
            
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-download");
            
            if (uploadResponse.getSuccess()) {
                String objectName = uploadResponse.getFileInfo().getObjectName();
                System.out.println("   📤 已上传文件: " + objectName);
                
                // 下载文件
                InputStream downloadStream = minioService.downloadFile(objectName);
                byte[] buffer = new byte[1024];
                StringBuilder contentBuilder = new StringBuilder();
                int bytesRead;
                while ((bytesRead = downloadStream.read(buffer)) != -1) {
                    contentBuilder.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
                }
                String downloadedContent = contentBuilder.toString();
                
                if (content.equals(downloadedContent)) {
                    System.out.println("   ✅ 下载成功，内容一致");
                    System.out.println("   📥 下载内容: " + downloadedContent);
                } else {
                    System.out.println("   ❌ 下载内容不一致");
                }
            } else {
                System.out.println("   ❌ 文件上传失败，无法进行下载测试");
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试获取文件信息
     */
    private static void testGetFileInfo(MinioService minioService) {
        System.out.println("📊 测试5: 获取文件信息");
        
        try {
            // 先上传一个文件
            String content = "文件信息测试内容";
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            
            MultipartFile file = new MockMultipartFile(
                "info-test",
                "info-test.txt",
                "text/plain",
                contentBytes
            );
            
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-info");
            
            if (uploadResponse.getSuccess()) {
                String objectName = uploadResponse.getFileInfo().getObjectName();
                System.out.println("   📤 已上传文件: " + objectName);
                
                // 获取文件信息
                MinioFileInfo fileInfo = minioService.getFileInfo(objectName);
                
                System.out.println("   ✅ 获取文件信息成功");
                System.out.println("   📁 文件名: " + fileInfo.getFileName());
                System.out.println("   📏 文件大小: " + fileInfo.getFileSize() + " bytes");
                System.out.println("   📄 内容类型: " + fileInfo.getContentType());
                System.out.println("   📂 存储桶: " + fileInfo.getBucketName());
                System.out.println("   🔗 访问URL: " + fileInfo.getFileUrl());
            } else {
                System.out.println("   ❌ 文件上传失败，无法获取文件信息");
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试生成预签名URL
     */
    private static void testGeneratePresignedUrl(MinioService minioService) {
        System.out.println("🔗 测试6: 生成预签名URL");
        
        try {
            // 先上传一个文件
            String content = "预签名URL测试内容";
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            
            MultipartFile file = new MockMultipartFile(
                "presigned-test",
                "presigned-test.txt",
                "text/plain",
                contentBytes
            );
            
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-presigned");
            
            if (uploadResponse.getSuccess()) {
                String objectName = uploadResponse.getFileInfo().getObjectName();
                System.out.println("   📤 已上传文件: " + objectName);
                
                // 生成预签名URL
                String presignedUrl = minioService.generatePresignedUrl(objectName, 60);
                
                System.out.println("   ✅ 生成预签名URL成功");
                System.out.println("   🔗 预签名URL: " + presignedUrl);
            } else {
                System.out.println("   ❌ 文件上传失败，无法生成预签名URL");
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * 测试文件删除
     */
    private static void testDeleteFile(MinioService minioService) {
        System.out.println("🗑️  测试7: 文件删除");
        
        try {
            // 先上传一个文件
            String content = "删除测试文件内容";
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            
            MultipartFile file = new MockMultipartFile(
                "delete-test",
                "delete-test.txt",
                "text/plain",
                contentBytes
            );
            
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-delete");
            
            if (uploadResponse.getSuccess()) {
                String objectName = uploadResponse.getFileInfo().getObjectName();
                System.out.println("   📤 已上传文件: " + objectName);
                
                // 验证文件存在
                if (minioService.fileExists(objectName)) {
                    System.out.println("   ✅ 文件存在，准备删除");
                    
                    // 删除文件
                    boolean deleteResult = minioService.deleteFile(objectName);
                    
                    if (deleteResult) {
                        System.out.println("   ✅ 文件删除成功");
                        
                        // 验证文件不存在
                        if (!minioService.fileExists(objectName)) {
                            System.out.println("   ✅ 确认文件已删除");
                        } else {
                            System.out.println("   ❌ 文件仍然存在");
                        }
                    } else {
                        System.out.println("   ❌ 文件删除失败");
                    }
                } else {
                    System.out.println("   ❌ 文件不存在，无法删除");
                }
            } else {
                System.out.println("   ❌ 文件上传失败，无法进行删除测试");
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ 测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
}
