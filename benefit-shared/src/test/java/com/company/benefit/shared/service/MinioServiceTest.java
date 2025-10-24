package com.company.benefit.shared.service;

import com.company.benefit.shared.config.MinioConfig;
import com.company.benefit.shared.dto.MinioFileInfo;
import com.company.benefit.shared.dto.MinioUploadRequest;
import com.company.benefit.shared.dto.MinioUploadResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MinIO 服务测试类
 */
@SpringBootTest
@ContextConfiguration(classes = {MinioConfig.class, MinioService.class})
public class MinioServiceTest {

    @Autowired
    private MinioService minioService;

    @Autowired
    private MinioConfig minioConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试上传文本文件
     */
    @Test
    public void testUploadTextFile() {
        System.out.println("=== 开始测试上传文本文件 ===");
        
        // 创建测试文件内容
        String content = "这是一个测试文件内容\n包含中文和英文\nTest file content with Chinese and English";
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        
        // 创建 MockMultipartFile
        MultipartFile file = new MockMultipartFile(
            "test-file",
            "test.txt",
            "text/plain",
            contentBytes
        );
        
        try {
            // 执行上传
            MinioUploadResponse response = minioService.uploadFile(file, "test-files");
            
            // 验证结果
            assertNotNull(response, "响应不能为空");
            assertTrue(response.getSuccess(), "上传应该成功");
            assertNotNull(response.getFileInfo(), "文件信息不能为空");
            assertNotNull(response.getAccessUrl(), "访问URL不能为空");
            
            System.out.println("✅ 文件上传成功！");
            System.out.println("📁 文件名: " + response.getFileInfo().getFileName());
            System.out.println("📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
            System.out.println("🔗 访问URL: " + response.getAccessUrl());
            System.out.println("📂 存储路径: " + response.getFileInfo().getObjectName());
            
        } catch (Exception e) {
            System.err.println("❌ 文件上传失败: " + e.getMessage());
            e.printStackTrace();
            fail("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 测试上传 Base64 文件
     */
    @Test
    public void testUploadBase64File() {
        System.out.println("=== 开始测试上传 Base64 文件 ===");
        
        // 创建测试内容
        String content = "这是一个 Base64 测试文件\nBase64 test file content";
        String base64Content = Base64.getEncoder().encodeToString(content.getBytes(StandardCharsets.UTF_8));
        
        // 创建上传请求
        MinioUploadRequest request = new MinioUploadRequest();
        request.setFileContent(base64Content);
        request.setFileName("base64-test.txt");
        request.setContentType("text/plain");
        request.setFilePath("test-files/base64");
        
        try {
            // 执行上传
            MinioUploadResponse response = minioService.uploadFile(request);
            
            // 验证结果
            assertNotNull(response, "响应不能为空");
            assertTrue(response.getSuccess(), "上传应该成功");
            assertNotNull(response.getFileInfo(), "文件信息不能为空");
            
            System.out.println("✅ Base64 文件上传成功！");
            System.out.println("📁 文件名: " + response.getFileInfo().getFileName());
            System.out.println("📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
            System.out.println("🔗 访问URL: " + response.getAccessUrl());
            
        } catch (Exception e) {
            System.err.println("❌ Base64 文件上传失败: " + e.getMessage());
            e.printStackTrace();
            fail("Base64 文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 测试上传图片文件
     */
    @Test
    public void testUploadImageFile() {
        System.out.println("=== 开始测试上传图片文件 ===");
        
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
        
        try {
            // 执行上传
            MinioUploadResponse response = minioService.uploadFile(file, "test-images");
            
            // 验证结果
            assertNotNull(response, "响应不能为空");
            assertTrue(response.getSuccess(), "上传应该成功");
            assertNotNull(response.getFileInfo(), "文件信息不能为空");
            
            System.out.println("✅ 图片文件上传成功！");
            System.out.println("📁 文件名: " + response.getFileInfo().getFileName());
            System.out.println("📏 文件大小: " + response.getFileInfo().getFileSize() + " bytes");
            System.out.println("🔗 访问URL: " + response.getAccessUrl());
            
        } catch (Exception e) {
            System.err.println("❌ 图片文件上传失败: " + e.getMessage());
            e.printStackTrace();
            fail("图片文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 测试文件下载
     */
    @Test
    public void testDownloadFile() {
        System.out.println("=== 开始测试文件下载 ===");
        
        // 先上传一个文件
        String content = "下载测试文件内容";
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        
        MultipartFile file = new MockMultipartFile(
            "download-test",
            "download-test.txt",
            "text/plain",
            contentBytes
        );
        
        try {
            // 上传文件
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-download");
            assertTrue(uploadResponse.getSuccess(), "文件上传应该成功");
            
            String objectName = uploadResponse.getFileInfo().getObjectName();
            System.out.println("📤 已上传文件: " + objectName);
            
            // 下载文件
            InputStream downloadStream = minioService.downloadFile(objectName);
            assertNotNull(downloadStream, "下载流不能为空");
            
            // 读取下载的内容
            byte[] buffer = new byte[1024];
            StringBuilder contentBuilder = new StringBuilder();
            int bytesRead;
            while ((bytesRead = downloadStream.read(buffer)) != -1) {
                contentBuilder.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
            }
            String downloadedContent = contentBuilder.toString();
            
            assertEquals(content, downloadedContent, "下载内容应该与上传内容一致");
            
            System.out.println("✅ 文件下载成功！");
            System.out.println("📥 下载内容: " + downloadedContent);
            
        } catch (Exception e) {
            System.err.println("❌ 文件下载失败: " + e.getMessage());
            e.printStackTrace();
            fail("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 测试获取文件信息
     */
    @Test
    public void testGetFileInfo() {
        System.out.println("=== 开始测试获取文件信息 ===");
        
        // 先上传一个文件
        String content = "文件信息测试内容";
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        
        MultipartFile file = new MockMultipartFile(
            "info-test",
            "info-test.txt",
            "text/plain",
            contentBytes
        );
        
        try {
            // 上传文件
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-info");
            assertTrue(uploadResponse.getSuccess(), "文件上传应该成功");
            
            String objectName = uploadResponse.getFileInfo().getObjectName();
            System.out.println("📤 已上传文件: " + objectName);
            
            // 获取文件信息
            MinioFileInfo fileInfo = minioService.getFileInfo(objectName);
            assertNotNull(fileInfo, "文件信息不能为空");
            
            System.out.println("✅ 获取文件信息成功！");
            System.out.println("📁 文件名: " + fileInfo.getFileName());
            System.out.println("📏 文件大小: " + fileInfo.getFileSize() + " bytes");
            System.out.println("📄 内容类型: " + fileInfo.getContentType());
            System.out.println("📂 存储桶: " + fileInfo.getBucketName());
            System.out.println("🔗 访问URL: " + fileInfo.getFileUrl());
            
        } catch (Exception e) {
            System.err.println("❌ 获取文件信息失败: " + e.getMessage());
            e.printStackTrace();
            fail("获取文件信息失败: " + e.getMessage());
        }
    }

    /**
     * 测试生成预签名 URL
     */
    @Test
    public void testGeneratePresignedUrl() {
        System.out.println("=== 开始测试生成预签名 URL ===");
        
        // 先上传一个文件
        String content = "预签名URL测试内容";
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        
        MultipartFile file = new MockMultipartFile(
            "presigned-test",
            "presigned-test.txt",
            "text/plain",
            contentBytes
        );
        
        try {
            // 上传文件
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-presigned");
            assertTrue(uploadResponse.getSuccess(), "文件上传应该成功");
            
            String objectName = uploadResponse.getFileInfo().getObjectName();
            System.out.println("📤 已上传文件: " + objectName);
            
            // 生成预签名 URL
            String presignedUrl = minioService.generatePresignedUrl(objectName, 60);
            assertNotNull(presignedUrl, "预签名URL不能为空");
            assertTrue(presignedUrl.contains("X-Amz-Signature"), "预签名URL应该包含签名参数");
            
            System.out.println("✅ 生成预签名URL成功！");
            System.out.println("🔗 预签名URL: " + presignedUrl);
            
        } catch (Exception e) {
            System.err.println("❌ 生成预签名URL失败: " + e.getMessage());
            e.printStackTrace();
            fail("生成预签名URL失败: " + e.getMessage());
        }
    }

    /**
     * 测试文件删除
     */
    @Test
    public void testDeleteFile() {
        System.out.println("=== 开始测试文件删除 ===");
        
        // 先上传一个文件
        String content = "删除测试文件内容";
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        
        MultipartFile file = new MockMultipartFile(
            "delete-test",
            "delete-test.txt",
            "text/plain",
            contentBytes
        );
        
        try {
            // 上传文件
            MinioUploadResponse uploadResponse = minioService.uploadFile(file, "test-delete");
            assertTrue(uploadResponse.getSuccess(), "文件上传应该成功");
            
            String objectName = uploadResponse.getFileInfo().getObjectName();
            System.out.println("📤 已上传文件: " + objectName);
            
            // 验证文件存在
            assertTrue(minioService.fileExists(objectName), "文件应该存在");
            
            // 删除文件
            boolean deleteResult = minioService.deleteFile(objectName);
            assertTrue(deleteResult, "文件删除应该成功");
            
            // 验证文件不存在
            assertFalse(minioService.fileExists(objectName), "文件应该已被删除");
            
            System.out.println("✅ 文件删除成功！");
            
        } catch (Exception e) {
            System.err.println("❌ 文件删除失败: " + e.getMessage());
            e.printStackTrace();
            fail("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 测试配置信息
     */
    @Test
    public void testConfiguration() {
        assertNotNull(minioConfig, "MinIO配置不能为空");
        assertNotNull(minioConfig.getEndpoint(), "服务器地址不能为空");
        assertNotNull(minioConfig.getPort(), "端口不能为空");
        assertNotNull(minioConfig.getAccessKey(), "访问密钥不能为空");
        assertNotNull(minioConfig.getSecretKey(), "秘密密钥不能为空");
        assertNotNull(minioConfig.getBucketName(), "存储桶名称不能为空");
    }
}
