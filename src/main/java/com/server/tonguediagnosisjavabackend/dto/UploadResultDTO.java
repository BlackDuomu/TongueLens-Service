package com.server.tonguediagnosisjavabackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件上传结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResultDTO {

    /**
     * 图片ID
     */
    private Long id;

    /**
     * 文件访问URL
     */
    private String objectUrl;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 上传时间
     */
    private String uploadedAt;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String contentType;
}
