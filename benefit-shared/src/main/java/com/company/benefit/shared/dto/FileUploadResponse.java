package com.company.benefit.shared.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传响应DTO
 */
@Data
public class FileUploadResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件URL
     */
    private String url;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String fileType;
}
