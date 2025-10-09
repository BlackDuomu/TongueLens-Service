package com.server.tonguediagnosisjavabackend.integration.impl;

import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地文件存储服务实现
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.local.base-path:./uploads}")
    private String basePath;

    @Value("${storage.local.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, String objectKey) {
        try {
            Path uploadDir = Paths.get(basePath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            Path filePath = uploadDir.resolve(objectKey);
            // 确保父目录存在
            Files.createDirectories(filePath.getParent());
            Files.copy(file.getInputStream(), filePath);

            String fileUrl = baseUrl + "/" + objectKey;
            log.info("File uploaded locally: {}", fileUrl);
            return fileUrl;

        } catch (IOException e) {
            log.error("Failed to upload file locally: {}", objectKey, e);
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public void deleteFile(String objectKey) {
        try {
            Path filePath = Paths.get(basePath).resolve(objectKey);
            Files.deleteIfExists(filePath);
            log.info("File deleted locally: {}", objectKey);
        } catch (IOException e) {
            log.error("Failed to delete file locally: {}", objectKey, e);
            throw new RuntimeException("File deletion failed", e);
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        return baseUrl + "/" + objectKey;
    }
}
