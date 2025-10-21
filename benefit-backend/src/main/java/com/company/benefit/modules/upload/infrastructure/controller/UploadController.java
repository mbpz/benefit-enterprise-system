package com.company.benefit.modules.upload.infrastructure.controller;

import com.company.benefit.modules.upload.application.service.UploadApplicationService;
import com.company.benefit.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadApplicationService uploadApplicationService;

    /**
     * 上传图片
     */
    @PostMapping("/image")
    public ApiResponse<Object> uploadImage(@RequestParam("file") MultipartFile file) {
        log.info("=== 开始处理文件上传请求 ===");
        log.info("上传图片请求: fileName={}, fileSize={}, contentType={}", 
                file.getOriginalFilename(), file.getSize(), file.getContentType());
        log.info("请求时间: {}", java.time.LocalDateTime.now());
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                return ApiResponse.error("只支持JPG/PNG格式的图片");
            }

            // 验证文件大小 (20MB)
            if (file.getSize() > 20 * 1024 * 1024) {
                return ApiResponse.error("文件大小不能超过20MB");
            }

            // 转换为Base64
            String fileContent = Base64.getEncoder().encodeToString(file.getBytes());

            // 调用上传服务
            log.info("开始调用上传服务...");
            Object result = uploadApplicationService.uploadImage(
                fileContent,
                file.getOriginalFilename(),
                contentType,
                file.getSize()
            );
            log.info("上传服务调用成功，返回结果: {}", result);

            return ApiResponse.success(result);

        } catch (IOException e) {
            log.error("文件上传IO异常: {}", e.getMessage(), e);
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传异常: {}", e.getMessage(), e);
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        } finally {
            log.info("=== 文件上传请求处理完成 ===");
        }
    }
}
