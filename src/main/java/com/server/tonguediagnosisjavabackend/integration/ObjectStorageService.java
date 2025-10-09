package com.server.tonguediagnosisjavabackend.integration;

import org.springframework.web.multipart.MultipartFile;

/**
 * 对象存储服务接口
 */
public interface ObjectStorageService {

    /**
     * 上传文件
     *
     * @param file 要上传的文件
     * @param objectKey 对象键（文件路径）
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String objectKey);

    /**
     * 删除文件
     *
     * @param objectKey 对象键（文件路径）
     */
    void deleteFile(String objectKey);

    /**
     * 获取文件访问URL
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件访问URL
     */
    String getFileUrl(String objectKey);
}
