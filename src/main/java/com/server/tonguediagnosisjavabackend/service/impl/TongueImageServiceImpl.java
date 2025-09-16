package com.server.tonguediagnosisjavabackend.service.impl;

import com.server.tonguediagnosisjavabackend.common.ErrorCode;
import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import com.server.tonguediagnosisjavabackend.exception.BusinessException;
import com.server.tonguediagnosisjavabackend.integration.ObjectStorageService;
import com.server.tonguediagnosisjavabackend.repository.TongueImageRepository;
import com.server.tonguediagnosisjavabackend.service.TongueImageService;
import com.server.tonguediagnosisjavabackend.util.FileNameUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TongueImageServiceImpl implements TongueImageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpeg", "image/png", "image/jpg");

    private final TongueImageRepository tongueImageRepository;
    private final ObjectStorageService objectStorageService;

    @Override
    public UploadResultDTO upload(Long userId, MultipartFile file) {
        validateImageFile(file);

        try {
            String objectKey = FileNameUtil.generateUniqueFileName(file.getOriginalFilename());
            String objectUrl = objectStorageService.uploadFile(file, objectKey);
            String fileHash = FileNameUtil.calculateFileHash(file.getBytes());

            TongueImage tongueImage = TongueImage.builder()
                    .userId(userId)
                    .objectUrl(objectUrl)
                    .originalName(file.getOriginalFilename())
                    .hash(fileHash)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            TongueImage saved = tongueImageRepository.save(tongueImage);

            log.info("舌象图片上传成功: userId={}, imageId={}, objectUrl={}", userId, saved.getId(), objectUrl);

            return UploadResultDTO.builder()
                    .imageId(saved.getId())
                    .objectUrl(objectUrl)
                    .originalName(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .uploadedAt(saved.getUploadedAt().toString())
                    .build();

        } catch (Exception e) {
            log.error("舌象图片上传失败: userId={}, fileName={}, 错误: {}", userId, file.getOriginalFilename(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.UPLOAD_FAILED, "文件上传失败: " + e.getMessage());
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_SIZE_EXCEEDED);
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BusinessException(ErrorCode.FILE_TYPE_NOT_SUPPORTED);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TongueImage findById(Long id) {
        return tongueImageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TONGUE_IMAGE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TongueImage> findByUserId(Long userId, Pageable pageable) {
        return tongueImageRepository.findByUserId(userId, pageable);
    }
}
