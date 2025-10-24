package com.company.benefit.shared.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * MinIO 文件上传请求 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MinioUploadRequest {
    
    /**
     * 文件内容（Base64 编码）
     */
    @NotBlank(message = "文件内容不能为空")
    private String fileContent;
    
    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    
    /**
     * 文件类型
     */
    private String contentType;
    
    /**
     * 存储路径（可选）
     */
    private String filePath;
    
    /**
     * 存储桶名称（可选，使用默认桶）
     */
    private String bucketName;
}
