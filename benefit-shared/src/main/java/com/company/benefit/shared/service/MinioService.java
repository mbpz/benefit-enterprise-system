package com.company.benefit.shared.service;

import com.company.benefit.shared.config.MinioConfig;
import com.company.benefit.shared.dto.MinioFileInfo;
import com.company.benefit.shared.dto.MinioUploadRequest;
import com.company.benefit.shared.dto.MinioUploadResponse;
import com.company.benefit.shared.exception.BusinessException;
import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 文件存储服务
 */
@Slf4j
@Service
public class MinioService {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioConfig minioConfig;

    /**
     * 上传文件（通过 MultipartFile）
     */
    public MinioUploadResponse uploadFile(MultipartFile file, String filePath) {
        try {
            String fileName = file.getOriginalFilename();
            String contentType = file.getContentType();
            long fileSize = file.getSize();
            
            // 生成唯一文件名
            String uniqueFileName = generateUniqueFileName(fileName);
            String objectName = StringUtils.hasText(filePath) ? filePath + "/" + uniqueFileName : uniqueFileName;
            
            // 确保存储桶存在
            ensureBucketExists(minioConfig.getBucketName());
            
            // 上传文件
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(file.getInputStream(), fileSize, -1)
                    .contentType(contentType)
                    .build()
            );
            
            // 生成文件信息
            MinioFileInfo fileInfo = new MinioFileInfo();
            fileInfo.setFileName(fileName);
            fileInfo.setFileSize(fileSize);
            fileInfo.setContentType(contentType);
            fileInfo.setFilePath(filePath);
            fileInfo.setUploadTime(LocalDateTime.now());
            fileInfo.setBucketName(minioConfig.getBucketName());
            fileInfo.setObjectName(objectName);
            
            // 生成访问 URL
            String accessUrl = getFileUrl(objectName);
            fileInfo.setFileUrl(accessUrl);
            
            log.info("文件上传成功: {}", objectName);
            return MinioUploadResponse.success(fileInfo, accessUrl);
            
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return MinioUploadResponse.failure("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件（通过 Base64 内容）
     */
    public MinioUploadResponse uploadFile(MinioUploadRequest request) {
        try {
            // 解码 Base64 内容
            byte[] fileBytes = Base64.getDecoder().decode(request.getFileContent());
            String contentType = request.getContentType();
            if (!StringUtils.hasText(contentType)) {
                contentType = "application/octet-stream";
            }
            
            // 生成唯一文件名
            String uniqueFileName = generateUniqueFileName(request.getFileName());
            String objectName = StringUtils.hasText(request.getFilePath()) 
                ? request.getFilePath() + "/" + uniqueFileName 
                : uniqueFileName;
            
            // 确保存储桶存在
            String bucketName = StringUtils.hasText(request.getBucketName()) 
                ? request.getBucketName() 
                : minioConfig.getBucketName();
            ensureBucketExists(bucketName);
            
            // 上传文件
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(new ByteArrayInputStream(fileBytes), fileBytes.length, -1)
                    .contentType(contentType)
                    .build()
            );
            
            // 生成文件信息
            MinioFileInfo fileInfo = new MinioFileInfo();
            fileInfo.setFileName(request.getFileName());
            fileInfo.setFileSize((long) fileBytes.length);
            fileInfo.setContentType(contentType);
            fileInfo.setFilePath(request.getFilePath());
            fileInfo.setUploadTime(LocalDateTime.now());
            fileInfo.setBucketName(bucketName);
            fileInfo.setObjectName(objectName);
            
            // 生成访问 URL
            String accessUrl = getFileUrl(objectName);
            fileInfo.setFileUrl(accessUrl);
            
            log.info("文件上传成功: {}", objectName);
            return MinioUploadResponse.success(fileInfo, accessUrl);
            
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return MinioUploadResponse.failure("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 下载文件
     */
    public InputStream downloadFile(String objectName) {
        try {
            return minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
        } catch (Exception e) {
            log.error("文件下载失败: {}", e.getMessage(), e);
            throw new BusinessException("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
            log.info("文件删除成功: {}", objectName);
            return true;
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取文件信息
     */
    public MinioFileInfo getFileInfo(String objectName) {
        try {
            StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
            
            MinioFileInfo fileInfo = new MinioFileInfo();
            fileInfo.setFileName(objectName.substring(objectName.lastIndexOf("/") + 1));
            fileInfo.setFileSize(stat.size());
            fileInfo.setContentType(stat.contentType());
            fileInfo.setFilePath(objectName.substring(0, objectName.lastIndexOf("/")));
            fileInfo.setUploadTime(stat.lastModified().toLocalDateTime());
            fileInfo.setBucketName(minioConfig.getBucketName());
            fileInfo.setObjectName(objectName);
            fileInfo.setFileUrl(getFileUrl(objectName));
            
            return fileInfo;
        } catch (Exception e) {
            log.error("获取文件信息失败: {}", e.getMessage(), e);
            throw new BusinessException("获取文件信息失败: " + e.getMessage());
        }
    }

    /**
     * 生成预签名 URL（用于临时访问）
     */
    public String generatePresignedUrl(String objectName, int expiryMinutes) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .expiry(expiryMinutes, TimeUnit.MINUTES)
                    .build()
            );
        } catch (Exception e) {
            log.error("生成预签名 URL 失败: {}", e.getMessage(), e);
            throw new BusinessException("生成预签名 URL 失败: " + e.getMessage());
        }
    }

    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 确保存储桶存在
     */
    private void ensureBucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build()
            );
            
            if (!exists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build()
                );
                log.info("创建存储桶: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("确保存储桶存在失败: {}", e.getMessage(), e);
            throw new BusinessException("存储桶操作失败: " + e.getMessage());
        }
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        if (StringUtils.hasText(originalFileName) && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * 获取文件访问 URL
     */
    private String getFileUrl(String objectName) {
        return minioConfig.getServerUrl() + "/" + minioConfig.getBucketName() + "/" + objectName;
    }
}
