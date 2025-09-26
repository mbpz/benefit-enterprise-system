package com.company.benefit.modules.upload.application.service.impl;

import com.company.benefit.modules.upload.application.service.UploadApplicationService;
import com.company.benefit.modules.upload.infrastructure.client.UploadDubboClient;
import com.company.benefit.shared.dto.FileUploadRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 文件上传应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UploadApplicationServiceImpl implements UploadApplicationService {

    private final UploadDubboClient uploadDubboClient;

    @Override
    public Object uploadImage(String fileContent, String fileName, String fileType, Long fileSize) {
        log.info("上传图片: fileName={}, fileType={}, fileSize={}", fileName, fileType, fileSize);

        try {
            // 构建请求
            FileUploadRequest request = new FileUploadRequest();
            request.setFileContent(fileContent);
            request.setFileName(fileName);
            request.setFileType(fileType);
            request.setFileSize(fileSize);

            // 调用文件上传服务
            return uploadDubboClient.uploadFile(request);

        } catch (Exception e) {
            log.error("上传图片失败: {}", e.getMessage(), e);
            throw new RuntimeException("上传图片失败: " + e.getMessage());
        }
    }
}
