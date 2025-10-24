package com.company.benefit.shared.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * MinIO 工具类
 */
@Slf4j
public class MinioUtil {

    /**
     * 支持的文件类型
     */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    );
    
    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
        "application/pdf", "application/msword", 
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/plain", "text/csv"
    );
    
    private static final List<String> ALLOWED_VIDEO_TYPES = Arrays.asList(
        "video/mp4", "video/avi", "video/mov", "video/wmv", "video/flv"
    );

    /**
     * 生成文件路径（按日期分类）
     */
    public static String generateFilePath(String category) {
        java.time.LocalDate now = java.time.LocalDate.now();
        String year = String.valueOf(now.getYear());
        String month = String.format("%02d", now.getMonthValue());
        String day = String.format("%02d", now.getDayOfMonth());
        
        if (StringUtils.hasText(category)) {
            return category + "/" + year + "/" + month + "/" + day;
        }
        return year + "/" + month + "/" + day;
    }

    /**
     * 生成唯一文件名
     */
    public static String generateUniqueFileName(String originalFileName) {
        String extension = "";
        if (StringUtils.hasText(originalFileName) && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * 验证文件类型是否允许
     */
    public static boolean isAllowedFileType(String contentType, String category) {
        if (!StringUtils.hasText(contentType)) {
            return false;
        }
        
        switch (category.toLowerCase()) {
            case "image":
                return ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase());
            case "document":
                return ALLOWED_DOCUMENT_TYPES.contains(contentType.toLowerCase());
            case "video":
                return ALLOWED_VIDEO_TYPES.contains(contentType.toLowerCase());
            case "all":
                return ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase()) ||
                       ALLOWED_DOCUMENT_TYPES.contains(contentType.toLowerCase()) ||
                       ALLOWED_VIDEO_TYPES.contains(contentType.toLowerCase());
            default:
                return false;
        }
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 根据文件扩展名推断内容类型
     */
    public static String getContentTypeByExtension(String fileName) {
        String extension = getFileExtension(fileName);
        
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "txt":
                return "text/plain";
            case "csv":
                return "text/csv";
            case "mp4":
                return "video/mp4";
            case "avi":
                return "video/avi";
            case "mov":
                return "video/mov";
            case "wmv":
                return "video/wmv";
            case "flv":
                return "video/flv";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * 格式化文件大小
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 验证文件大小
     */
    public static boolean isValidFileSize(long fileSize, long maxSize) {
        return fileSize > 0 && fileSize <= maxSize;
    }

    /**
     * 清理文件名（移除特殊字符）
     */
    public static String sanitizeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "unnamed";
        }
        
        // 移除或替换特殊字符
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
                      .replaceAll("_{2,}", "_")
                      .replaceAll("^_|_$", "");
    }

    /**
     * 检查是否为图片文件
     */
    public static boolean isImageFile(String contentType) {
        return ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase());
    }

    /**
     * 检查是否为文档文件
     */
    public static boolean isDocumentFile(String contentType) {
        return ALLOWED_DOCUMENT_TYPES.contains(contentType.toLowerCase());
    }

    /**
     * 检查是否为视频文件
     */
    public static boolean isVideoFile(String contentType) {
        return ALLOWED_VIDEO_TYPES.contains(contentType.toLowerCase());
    }
}
