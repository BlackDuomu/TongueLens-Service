package com.server.tonguediagnosisjavabackend.repository;

import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TongueImageRepository extends JpaRepository<TongueImage, Long> {

    Page<TongueImage> findByUserIdOrderByUploadedAtDesc(Long userId, Pageable pageable);

    Page<TongueImage> findByUserId(Long userId, Pageable pageable);
}

