package com.company.benefit.shared.service;

import com.company.benefit.shared.dto.MinioFileInfo;
import com.company.benefit.shared.dto.MinioUploadRequest;
import com.company.benefit.shared.dto.MinioUploadResponse;
import com.company.benefit.shared.dubbo.MinioDubboService;
import com.company.benefit.shared.util.MinioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 文件存储 Dubbo 服务实现
 */
@Slf4j
@Service
public class MinioDubboServiceImpl implements MinioDubboService {

    @Autowired
    private MinioService minioService;

    @Override
    public MinioUploadResponse uploadFile(MultipartFile file, String filePath) {
        return minioService.uploadFile(file, filePath);
    }

    @Override
    public MinioUploadResponse uploadFile(MinioUploadRequest request) {
        return minioService.uploadFile(request);
    }

    @Override
    public InputStream downloadFile(String objectName) {
        return minioService.downloadFile(objectName);
    }

    @Override
    public Boolean deleteFile(String objectName) {
        return minioService.deleteFile(objectName);
    }

    @Override
    public MinioFileInfo getFileInfo(String objectName) {
        return minioService.getFileInfo(objectName);
    }

    @Override
    public String generatePresignedUrl(String objectName, Integer expiryMinutes) {
        return minioService.generatePresignedUrl(objectName, expiryMinutes);
    }

    @Override
    public Boolean fileExists(String objectName) {
        return minioService.fileExists(objectName);
    }

    @Override
    public MinioUploadResponse uploadImage(MultipartFile file, String filePath) {
        // 验证文件类型
        if (!MinioUtil.isImageFile(file.getContentType())) {
            return MinioUploadResponse.failure("不支持的文件类型，仅支持图片文件");
        }
        
        // 验证文件大小（最大 10MB）
        if (!MinioUtil.isValidFileSize(file.getSize(), 10 * 1024 * 1024)) {
            return MinioUploadResponse.failure("文件大小超过限制，最大支持 10MB");
        }
        
        // 生成图片文件路径
        String imagePath = MinioUtil.generateFilePath("images");
        if (filePath != null && !filePath.isEmpty()) {
            imagePath = filePath + "/" + imagePath;
        }
        
        return minioService.uploadFile(file, imagePath);
    }

    @Override
    public MinioUploadResponse uploadDocument(MultipartFile file, String filePath) {
        // 验证文件类型
        if (!MinioUtil.isDocumentFile(file.getContentType())) {
            return MinioUploadResponse.failure("不支持的文件类型，仅支持文档文件");
        }
        
        // 验证文件大小（最大 50MB）
        if (!MinioUtil.isValidFileSize(file.getSize(), 50 * 1024 * 1024)) {
            return MinioUploadResponse.failure("文件大小超过限制，最大支持 50MB");
        }
        
        // 生成文档文件路径
        String documentPath = MinioUtil.generateFilePath("documents");
        if (filePath != null && !filePath.isEmpty()) {
            documentPath = filePath + "/" + documentPath;
        }
        
        return minioService.uploadFile(file, documentPath);
    }

    @Override
    public MinioUploadResponse uploadVideo(MultipartFile file, String filePath) {
        // 验证文件类型
        if (!MinioUtil.isVideoFile(file.getContentType())) {
            return MinioUploadResponse.failure("不支持的文件类型，仅支持视频文件");
        }
        
        // 验证文件大小（最大 500MB）
        if (!MinioUtil.isValidFileSize(file.getSize(), 500 * 1024 * 1024)) {
            return MinioUploadResponse.failure("文件大小超过限制，最大支持 500MB");
        }
        
        // 生成视频文件路径
        String videoPath = MinioUtil.generateFilePath("videos");
        if (filePath != null && !filePath.isEmpty()) {
            videoPath = filePath + "/" + videoPath;
        }
        
        return minioService.uploadFile(file, videoPath);
    }
}
