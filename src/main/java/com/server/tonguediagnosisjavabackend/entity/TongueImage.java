package com.server.tonguediagnosisjavabackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tongue_images", indexes = {
        @Index(name = "idx_user_uploaded", columnList = "userId, uploadedAt")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TongueImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "object_url", nullable = false, length = 500)
    private String objectUrl;

    @Column(name = "original_name", length = 255)
    private String originalName;

    @Column(length = 64)
    private String hash;

    @Column(name = "file_size")
    private Long fileSize;

    @CreationTimestamp
    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;
}

