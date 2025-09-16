package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import com.server.tonguediagnosisjavabackend.service.TongueImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/tongue")
@RequiredArgsConstructor
public class TongueController {

    private final TongueImageService tongueImageService;

    /**
     * 上传舌象图片
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<UploadResultDTO>> upload(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        // 从JWT中获取用户ID
        Long userId = Long.parseLong(authentication.getName());

        UploadResultDTO result = tongueImageService.upload(userId, file);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 获取用户的舌象图片列表（分页）
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Page<TongueImage>>> getTongueImages(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            Authentication authentication) {

        Long userId = Long.parseLong(authentication.getName());

        Pageable pageable = PageRequest.of(page, size, Sort.by("uploadedAt").descending());
        Page<TongueImage> tongueImages = tongueImageService.findByUserId(userId, pageable);

        return ResponseEntity.ok(ApiResponse.success(tongueImages));
    }

    /**
     * 获取指定舌象图片详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TongueImage>> getTongueImage(
            @PathVariable Long id,
            Authentication authentication) {

        TongueImage tongueImage = tongueImageService.findById(id);

        // 验证用户权限
        Long userId = Long.parseLong(authentication.getName());
        if (!tongueImage.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(ApiResponse.error(3001, "无权访问该资源"));
        }

        return ResponseEntity.ok(ApiResponse.success(tongueImage));
    }
}
