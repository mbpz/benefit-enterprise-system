package com.company.benefit.modules.upload.application.service;

/**
 * 文件上传应用服务接口
 */
public interface UploadApplicationService {

    /**
     * 上传图片
     */
    Object uploadImage(String fileContent, String fileName, String fileType, Long fileSize);
}
