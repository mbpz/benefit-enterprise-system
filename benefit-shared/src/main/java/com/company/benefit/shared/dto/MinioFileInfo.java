package com.company.benefit.shared.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MinIO 文件信息 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MinioFileInfo {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件类型
     */
    private String contentType;
    
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 文件 URL
     */
    private String fileUrl;
    
    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;
    
    /**
     * 存储桶名称
     */
    private String bucketName;
    
    /**
     * 对象名称
     */
    private String objectName;
}
