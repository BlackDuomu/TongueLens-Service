package com.server.tonguediagnosisjavabackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports", indexes = {
        @Index(name = "idx_user_created", columnList = "userId, createdAt")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "tongue_image_id", nullable = false)
    private Long tongueImageId;

    @Column(name = "body_type", length = 50)
    private String bodyType;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "suggestions_json", columnDefinition = "TEXT")
    private String suggestionsJson;

    @Column(name = "ai_raw_json", columnDefinition = "TEXT")
    private String aiRawJson;

    @Column(name = "heatmap_url", length = 500)
    private String heatmapUrl;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(length = 20)
    private String status = "GENERATED";

    @Column(name = "model_version", length = 20)
    private String modelVersion;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
