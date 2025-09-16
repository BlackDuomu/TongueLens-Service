package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.dto.UploadResultDTO;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface TongueImageService {

    UploadResultDTO upload(Long userId, MultipartFile file);

    TongueImage findById(Long id);

    Page<TongueImage> findByUserId(Long userId, Pageable pageable);
}
