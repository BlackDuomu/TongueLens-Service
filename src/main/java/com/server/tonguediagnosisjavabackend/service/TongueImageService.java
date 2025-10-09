package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

/**
 * 舌象图片服务接口
 */
public interface TongueImageService {

    /**
     * 上传舌象图片
     * @param userId 用户ID
     * @param file 图片文件
     * @return 上传结果
     */
    UploadResultDTO upload(Long userId, MultipartFile file);

    /**
     * 根据ID查询舌象图片
     * @param id 图片ID
     * @return 舌象图片信息
     */
    TongueImage findById(Long id);

    /**
     * 根据用户ID分页查询舌象图片
     * @param userId 用户ID
     * @param pageable 分页信息
     * @return 舌象图片分页数据
     */
    Page<TongueImage> findByUserId(Long userId, Pageable pageable);

    /**
     * 删除舌象图片
     * @param id 图片ID
     */
    void deleteById(Long id);
}
