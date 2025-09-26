package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.FileUploadRequest;
import com.company.benefit.shared.dto.FileUploadResponse;

/**
 * 文件上传Dubbo服务接口
 */
public interface FileUploadDubboService {

    /**
     * 上传文件
     */
    FileUploadResponse uploadFile(FileUploadRequest request);
}
