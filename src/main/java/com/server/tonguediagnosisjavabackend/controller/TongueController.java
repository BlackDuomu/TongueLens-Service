package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import com.server.tonguediagnosisjavabackend.service.TongueImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 舌象图片控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/tongue")
@RequiredArgsConstructor
public class TongueController {

    private final TongueImageService tongueImageService;

    /**
     * 上传舌象图片
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UploadResultDTO> uploadTongueImage(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            Long userId = Long.valueOf(authentication.getName());
            log.info("User {} uploading tongue image: {}", userId, file.getOriginalFilename());

            UploadResultDTO result = tongueImageService.upload(userId, file);

            return ApiResponse.success(result, "图片上传成功");

        } catch (IllegalArgumentException e) {
            log.warn("Invalid file upload request: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to upload tongue image", e);
            return ApiResponse.error("图片上传失败，请重试");
        }
    }

    /**
     * 分页查询用户的舌象图片
     */
    @GetMapping("/images")
    public ApiResponse<Page<TongueImage>> getUserTongueImages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        try {
            Long userId = Long.valueOf(authentication.getName());
            Pageable pageable = PageRequest.of(page, size);
            Page<TongueImage> images = tongueImageService.findByUserId(userId, pageable);

            return ApiResponse.success(images, "查询成功");

        } catch (Exception e) {
            log.error("Failed to query tongue images for user", e);
            return ApiResponse.error("查询失败，请重试");
        }
    }

    /**
     * 根据ID查询舌象图片详情
     */
    @GetMapping("/images/{id}")
    public ApiResponse<TongueImage> getTongueImageById(
            @PathVariable Long id,
            Authentication authentication) {

        try {
            Long userId = Long.valueOf(authentication.getName());
            TongueImage image = tongueImageService.findById(id);

            // 验证图片所有权
            if (!image.getUserId().equals(userId)) {
                return ApiResponse.error("无权访问该图片");
            }

            return ApiResponse.success(image, "查询成功");

        } catch (RuntimeException e) {
            log.warn("Tongue image not found: {}", id);
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to query tongue image: {}", id, e);
            return ApiResponse.error("查询失败，请重试");
        }
    }

    /**
     * 删除舌象图片
     */
    @DeleteMapping("/images/{id}")
    public ApiResponse<Void> deleteTongueImage(
            @PathVariable Long id,
            Authentication authentication) {

        try {
            Long userId = Long.valueOf(authentication.getName());
            // 先查询图片确认所有权
            TongueImage image = tongueImageService.findById(id);
            if (!image.getUserId().equals(userId)) {
                return ApiResponse.error("无权删除该图片");
            }

            tongueImageService.deleteById(id);

            log.info("User {} deleted tongue image: {}", userId, id);
            return ApiResponse.success(null, "图片删除成功");

        } catch (RuntimeException e) {
            log.warn("Failed to delete tongue image: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to delete tongue image: {}", id, e);
            return ApiResponse.error("删除失败，请重试");
        }
    }

    /**
     * 获取用户上传统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<Object> getUserUploadStats(Authentication authentication) {
        try {
            Long userId = Long.valueOf(authentication.getName());
            Pageable pageable = PageRequest.of(0, 1);
            Page<TongueImage> page = tongueImageService.findByUserId(userId, pageable);

            return ApiResponse.success(
                    new Object() {
                        public final long totalImages = page.getTotalElements();
                        public final long totalPages = page.getTotalPages();
                    },
                    "统计查询成功"
            );

        } catch (Exception e) {
            log.error("Failed to get upload stats", e);
            return ApiResponse.error("统计查询失败");
        }
    }
}
