package com.company.benefit.modules.upload.infrastructure.client;

import com.company.benefit.shared.dubbo.FileUploadDubboService;
import com.company.benefit.shared.dto.FileUploadRequest;
import com.company.benefit.shared.dto.FileUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 文件上传Dubbo客户端
 */
@Slf4j
@Component
public class UploadDubboClient {

    @DubboReference
    private FileUploadDubboService fileUploadDubboService;

    /**
     * 调用文件上传服务
     */
    public FileUploadResponse uploadFile(FileUploadRequest request) {
        log.info("调用文件上传服务: fileName={}", request.getFileName());
        return fileUploadDubboService.uploadFile(request);
    }
}
