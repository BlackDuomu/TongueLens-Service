package com.server.tonguediagnosisjavabackend.integration.impl;

import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * MinIO 存储实现占位：当前项目已切换为本地存储，只有当 storage.type=minio 时才会装配。
 * 为避免与本地实现冲突，这里提供占位实现并在未启用时不会被装配。
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "storage.type", havingValue = "minio")
public class MinioStorageServiceImpl implements ObjectStorageService {

    @Override
    public String uploadFile(MultipartFile file, String objectKey) {
        throw new UnsupportedOperationException("MinIO 未启用（storage.type!=minio），请将 storage.type 设置为 local 或启用 MinIO 配置");
    }

    @Override
    public void deleteFile(String objectKey) {
        throw new UnsupportedOperationException("MinIO 未启用（storage.type!=minio）");
    }

    @Override
    public String getFileUrl(String objectKey) {
        throw new UnsupportedOperationException("MinIO 未启用（storage.type!=minio）");
    }
}
