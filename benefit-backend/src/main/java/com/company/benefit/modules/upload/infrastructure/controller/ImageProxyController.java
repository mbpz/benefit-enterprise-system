package com.company.benefit.modules.upload.infrastructure.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 图片代理控制器
 * 用于代理访问benefit-product-service上传的图片文件
 */
@Slf4j
@RestController
@RequestMapping("/upload")
public class ImageProxyController {

    @Value("${file.proxy.upload-path:../benefit-product-service/uploads}")
    private String uploadPath;

    /**
     * 代理访问图片文件
     * @param filename 文件名
     * @return 图片资源
     */
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        log.info("代理访问图片: {}", filename);
        
        try {
            // 构建文件路径
            Path filePath = Paths.get(uploadPath, filename);
            File file = filePath.toFile();
            
            // 检查文件是否存在
            if (!file.exists() || !file.isFile()) {
                log.warn("图片文件不存在: {}", filePath);
                return ResponseEntity.notFound().build();
            }
            
            // 检查文件大小
            if (file.length() == 0) {
                log.warn("图片文件为空: {}", filePath);
                return ResponseEntity.notFound().build();
            }
            
            // 获取文件MIME类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                // 根据文件扩展名设置默认类型
                if (filename.toLowerCase().endsWith(".png")) {
                    contentType = "image/png";
                } else if (filename.toLowerCase().endsWith(".jpg") || filename.toLowerCase().endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else {
                    contentType = "application/octet-stream";
                }
            }
            
            // 创建资源
            Resource resource = new FileSystemResource(file);
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(file.length());
            headers.setCacheControl("public, max-age=3600"); // 缓存1小时
            
            log.info("成功代理图片: {}, 大小: {} bytes, 类型: {}", filename, file.length(), contentType);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("代理访问图片失败: {}, 错误: {}", filename, e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
