package com.server.tonguediagnosisjavabackend.integration;

import org.springframework.web.multipart.MultipartFile;

public interface ObjectStorageService {

    /**
     * 上传文件到对象存储
     * @param file 文件
     * @param objectKey 对象键名
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String objectKey);

    /**
     * 删除文件
     * @param objectKey 对象键名
     */
    void deleteFile(String objectKey);

    /**
     * 获取文件访问URL
     * @param objectKey 对象键名
     * @return 文件访问URL
     */
    String getFileUrl(String objectKey);
}
