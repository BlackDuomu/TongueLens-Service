package com.server.tonguediagnosisjavabackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDTO {

    private Long id;
    private Long userId;
    private Long tongueImageId;
    private String bodyType;
    private Double confidence;
    private List<String> suggestions;
    private String heatmapUrl;
    private String pdfUrl;
    private String status;
    private String modelVersion;
    private String createdAt;
    private String updatedAt;
}
