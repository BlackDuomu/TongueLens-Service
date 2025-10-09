package com.server.tonguediagnosisjavabackend.service.impl;

import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import com.server.tonguediagnosisjavabackend.repository.TongueImageRepository;
import com.server.tonguediagnosisjavabackend.service.TongueImageService;
import com.server.tonguediagnosisjavabackend.util.TongueImageStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 舌象图片服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TongueImageServiceImpl implements TongueImageService {

    private final TongueImageStorageUtil tongueImageStorageUtil;
    private final TongueImageRepository tongueImageRepository;

    @Override
    @Transactional
    public UploadResultDTO upload(Long userId, MultipartFile file) {
        try {
            // 上传文件到存储服务
            String objectUrl = tongueImageStorageUtil.uploadTongueImage(userId, file);

            // 生成文件哈希（简单实现）
            String fileHash = generateFileHash(file);

            // 保存到数据库
            TongueImage tongueImage = TongueImage.builder()
                    .userId(userId)
                    .objectUrl(objectUrl)
                    .originalName(file.getOriginalFilename())
                    .hash(fileHash)
                    .fileSize(file.getSize())
                    .uploadedAt(LocalDateTime.now())
                    .build();

            TongueImage saved = tongueImageRepository.save(tongueImage);

            return UploadResultDTO.builder()
                    .id(saved.getId())
                    .objectUrl(saved.getObjectUrl())
                    .originalName(saved.getOriginalName())
                    .uploadedAt(saved.getUploadedAt().toString())
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .build();

        } catch (Exception e) {
            log.error("Failed to upload tongue image for user: {}", userId, e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Page<TongueImage> findByUserId(Long userId, Pageable pageable) {
        return tongueImageRepository.findByUserIdOrderByUploadedAtDesc(userId, pageable);
    }

    @Override
    public TongueImage findById(Long id) {
        return tongueImageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("舌象图片不存在，ID: " + id));
    }

    /**
     * 生成文件哈希（简单实现）
     */
    private String generateFileHash(MultipartFile file) {
        return String.valueOf((file.getOriginalFilename() + file.getSize() + System.currentTimeMillis()).hashCode());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        TongueImage tongueImage = findById(id);

        try {
            // 从存储服务删除文件
            tongueImageStorageUtil.deleteTongueImage(tongueImage.getObjectUrl());
        } catch (Exception e) {
            log.error("Failed to delete file from storage: {}", tongueImage.getObjectUrl(), e);
            // 继续删除数据库记录，即使文件删除失败
        }

        // 从数据库删除记录
        tongueImageRepository.deleteById(id);
        log.info("Deleted tongue image record: {}", id);
    }
}
