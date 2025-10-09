package com.server.tonguediagnosisjavabackend.util;

import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * 舌象图片存储工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TongueImageStorageUtil {

    private final ObjectStorageService objectStorageService;

    /**
     * 上传舌象图片
     *
     * @param userId 用户ID
     * @param file   图片文件
     * @return 文件访问URL
     */
    public String uploadTongueImage(Long userId, MultipartFile file) {
        // 验证文件
        validateImageFile(file);

        // 生成唯一的对象键
        String objectKey = generateObjectKey(userId, file.getOriginalFilename());

        // 上传文件
        String fileUrl = objectStorageService.uploadFile(file, objectKey);

        log.info("Successfully uploaded tongue image for user {}: {}", userId, fileUrl);
        return fileUrl;
    }

    /**
     * 删除舌象图片
     *
     * @param objectUrl 文件URL
     */
    public void deleteTongueImage(String objectUrl) {
        try {
            String objectKey = extractObjectKeyFromUrl(objectUrl);
            objectStorageService.deleteFile(objectKey);
            log.info("Successfully deleted tongue image: {}", objectUrl);
        } catch (Exception e) {
            log.error("Failed to delete tongue image: {}", objectUrl, e);
            throw new RuntimeException("删除图片失败", e);
        }
    }

    /**
     * 验证图片文件
     */
    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 检查文件大小（5MB限制）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("文件大小不能超过5MB");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只支持图片文件");
        }

        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidImageExtension(originalFilename)) {
            throw new IllegalArgumentException("不支持的图片格式，仅支持 jpg、jpeg、png、bmp 格式");
        }
    }

    /**
     * 检查是否为有效的图片扩展名
     */
    private boolean isValidImageExtension(String filename) {
        String lowerCase = filename.toLowerCase();
        return lowerCase.endsWith(".jpg") || lowerCase.endsWith(".jpeg") ||
                lowerCase.endsWith(".png") || lowerCase.endsWith(".bmp");
    }

    /**
     * 生成对象存储的键
     */
    private String generateObjectKey(Long userId, String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().replace("-", "");

        return String.format("tongue/%d/%s_%s%s", userId, timestamp, uuid, extension);
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    /**
     * 从URL中提取对象键
     */
    private String extractObjectKeyFromUrl(String objectUrl) {
        if (objectUrl == null || objectUrl.isEmpty()) {
            throw new IllegalArgumentException("无效的文件URL");
        }

        // 处理 MinIO URL: http://localhost:9000/tongue-images/tongue/1/123_abc.jpg
        int bucketIndex = objectUrl.indexOf("/tongue-images/");
        if (bucketIndex != -1) {
            return objectUrl.substring(bucketIndex + "/tongue-images/".length());
        }

        // 处理本地文件 URL: http://localhost:8080/uploads/tongue/1/123_abc.jpg
        int uploadsIndex = objectUrl.indexOf("/uploads/");
        if (uploadsIndex != -1) {
            return objectUrl.substring(uploadsIndex + "/uploads/".length());
        }

        // 如果无法解析，返回文件名部分
        int lastSlashIndex = objectUrl.lastIndexOf('/');
        if (lastSlashIndex != -1) {
            return objectUrl.substring(lastSlashIndex + 1);
        }

        throw new IllegalArgumentException("无法解析文件URL: " + objectUrl);
    }
}
