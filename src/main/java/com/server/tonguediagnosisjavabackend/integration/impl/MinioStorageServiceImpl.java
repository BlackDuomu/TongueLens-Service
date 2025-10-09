package com.server.tonguediagnosisjavabackend.integration.impl;

import com.server.tonguediagnosisjavabackend.config.MinioConfig;
import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;

/**
 * MinIO 存储服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "minio")
public class MinioStorageServiceImpl implements ObjectStorageService {

    private final MinioClient minioClient;
    private final MinioConfig.MinioProperties minioProperties;

    @PostConstruct
    public void init() {
        try {
            // 检查并创建存储桶
            boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .build()
            );

            if (!exists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .build()
                );
                log.info("Created MinIO bucket: {}", minioProperties.getBucket());
            }
        } catch (Exception e) {
            log.error("Failed to initialize MinIO bucket", e);
            throw new RuntimeException("MinIO initialization failed", e);
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String objectKey) {
        try {
            InputStream inputStream = file.getInputStream();

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(objectKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );

            // 返回文件访问URL
            String fileUrl = minioProperties.getBaseUrl() + "/" + minioProperties.getBucket() + "/" + objectKey;
            log.info("File uploaded to MinIO: {}", fileUrl);
            return fileUrl;

        } catch (Exception e) {
            log.error("Failed to upload file to MinIO: {}", objectKey, e);
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public void deleteFile(String objectKey) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(objectKey)
                    .build()
            );
            log.info("File deleted from MinIO: {}", objectKey);
        } catch (Exception e) {
            log.error("Failed to delete file from MinIO: {}", objectKey, e);
            throw new RuntimeException("File deletion failed", e);
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        return minioProperties.getBaseUrl() + "/" + minioProperties.getBucket() + "/" + objectKey;
    }
}
