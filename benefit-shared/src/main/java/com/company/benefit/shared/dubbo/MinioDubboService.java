package com.company.benefit.shared.dubbo;

import com.company.benefit.shared.dto.MinioFileInfo;
import com.company.benefit.shared.dto.MinioUploadRequest;
import com.company.benefit.shared.dto.MinioUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 文件存储 Dubbo 服务接口
 */
public interface MinioDubboService {

    /**
     * 上传文件（通过 MultipartFile）
     */
    MinioUploadResponse uploadFile(MultipartFile file, String filePath);

    /**
     * 上传文件（通过 Base64 内容）
     */
    MinioUploadResponse uploadFile(MinioUploadRequest request);

    /**
     * 下载文件
     */
    InputStream downloadFile(String objectName);

    /**
     * 删除文件
     */
    Boolean deleteFile(String objectName);

    /**
     * 获取文件信息
     */
    MinioFileInfo getFileInfo(String objectName);

    /**
     * 生成预签名 URL（用于临时访问）
     */
    String generatePresignedUrl(String objectName, Integer expiryMinutes);

    /**
     * 检查文件是否存在
     */
    Boolean fileExists(String objectName);

    /**
     * 上传图片文件
     */
    MinioUploadResponse uploadImage(MultipartFile file, String filePath);

    /**
     * 上传文档文件
     */
    MinioUploadResponse uploadDocument(MultipartFile file, String filePath);

    /**
     * 上传视频文件
     */
    MinioUploadResponse uploadVideo(MultipartFile file, String filePath);
}
