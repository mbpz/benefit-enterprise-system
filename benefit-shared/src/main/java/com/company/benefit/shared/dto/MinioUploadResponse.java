package com.company.benefit.shared.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MinIO 文件上传响应 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MinioUploadResponse {
    
    /**
     * 是否上传成功
     */
    private Boolean success;
    
    /**
     * 文件信息
     */
    private MinioFileInfo fileInfo;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;
    
    /**
     * 文件访问 URL
     */
    private String accessUrl;
    
    /**
     * 创建成功响应
     */
    public static MinioUploadResponse success(MinioFileInfo fileInfo, String accessUrl) {
        MinioUploadResponse response = new MinioUploadResponse();
        response.setSuccess(true);
        response.setFileInfo(fileInfo);
        response.setAccessUrl(accessUrl);
        response.setUploadTime(LocalDateTime.now());
        return response;
    }
    
    /**
     * 创建失败响应
     */
    public static MinioUploadResponse failure(String errorMessage) {
        MinioUploadResponse response = new MinioUploadResponse();
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        response.setUploadTime(LocalDateTime.now());
        return response;
    }
}
