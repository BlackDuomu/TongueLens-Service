package com.server.tonguediagnosisjavabackend.integration.impl;

import com.server.tonguediagnosisjavabackend.exception.BusinessException;
import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
@Slf4j
public class    LocalFileStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.local.base-path:./uploads}")
    private String basePath;

    @Value("${storage.local.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, String objectKey) {
        try {
            // 确保上传目录存在
            Path uploadDir = Paths.get(basePath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 构建文件路径
            Path filePath = uploadDir.resolve(objectKey);

            // 确保子目录存在
            Path parentDir = filePath.getParent();
            if (!Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }

            // 保存文件
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            log.info("文件上传成功: {}", objectKey);
            return getFileUrl(objectKey);

        } catch (IOException e) {
            log.error("文件上传失败: {}, 错误: {}", objectKey, e.getMessage(), e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String objectKey) {
        try {
            Path filePath = Paths.get(basePath, objectKey);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", objectKey);
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}, 错误: {}", objectKey, e.getMessage(), e);
            throw new BusinessException("文件删除失败: " + e.getMessage());
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        return baseUrl + "/" + objectKey;
    }
}
