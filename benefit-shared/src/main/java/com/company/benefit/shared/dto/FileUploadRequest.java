package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传请求DTO
 */
@Data
public class FileUploadRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件内容（Base64编码）
     */
    private String fileContent;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件大小
     */
    private Long fileSize;
}
