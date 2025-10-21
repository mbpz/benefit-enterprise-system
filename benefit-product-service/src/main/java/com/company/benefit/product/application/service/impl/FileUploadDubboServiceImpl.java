package com.company.benefit.product.application.service.impl;

import com.company.benefit.shared.dubbo.FileUploadDubboService;
import com.company.benefit.shared.dto.FileUploadRequest;
import com.company.benefit.shared.dto.FileUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

/**
 * 文件上传Dubbo服务实现
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "DEFAULT_GROUP")
public class FileUploadDubboServiceImpl implements FileUploadDubboService {

    @Value("${file.upload.path:/tmp/benefit-uploads}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:http://localhost:8085/upload}")
    private String urlPrefix;

    @Override
    public FileUploadResponse uploadFile(FileUploadRequest request) {
        log.info("Dubbo调用上传文件: fileName={}, fileSize={}", request.getFileName(), request.getFileSize());

        try {
            // 验证文件类型
            if (!isValidImageType(request.getFileType())) {
                throw new RuntimeException("不支持的文件类型: " + request.getFileType());
            }

            // 验证文件大小 (20MB限制)
            if (request.getFileSize() > 20 * 1024 * 1024) {
                throw new RuntimeException("文件大小不能超过20MB");
            }

            // 创建上传目录
            createUploadDirectory();

            // 生成唯一文件名
            String fileExtension = getFileExtension(request.getFileName());
            String uniqueFileName = generateUniqueFileName(fileExtension);

            // 保存文件
            String filePath = saveFile(request.getFileContent(), uniqueFileName);

            // 构建响应
            FileUploadResponse response = new FileUploadResponse();
            response.setUrl(urlPrefix + "/" + uniqueFileName);
            response.setFileName(request.getFileName());
            response.setFileSize(request.getFileSize());
            response.setFileType(request.getFileType());

            log.info("文件上传成功: url={}", response.getUrl());
            return response;

        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 验证是否为有效的图片类型
     */
    private boolean isValidImageType(String fileType) {
        return "image/jpeg".equals(fileType) || 
               "image/png".equals(fileType) || 
               "image/jpg".equals(fileType);
    }

    /**
     * 创建上传目录
     */
    private void createUploadDirectory() {
        try {
            Path path = Paths.get(uploadPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建上传目录: {}", uploadPath);
            }
        } catch (IOException e) {
            log.error("创建上传目录失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建上传目录失败");
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (StringUtils.hasText(fileName) && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return ".jpg"; // 默认扩展名
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFileName(String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + "_" + uuid + extension;
    }

    /**
     * 保存文件
     */
    private String saveFile(String fileContent, String fileName) throws IOException {
        // 解码Base64内容
        byte[] fileBytes = Base64.getDecoder().decode(fileContent);
        
        // 构建完整文件路径
        String fullPath = uploadPath + File.separator + fileName;
        
        // 写入文件
        try (FileOutputStream fos = new FileOutputStream(fullPath)) {
            fos.write(fileBytes);
        }
        
        log.info("文件保存成功: {}", fullPath);
        return fullPath;
    }
}
