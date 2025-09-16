package com.server.tonguediagnosisjavabackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiResultDTO {

    private String bodyType;
    private Double confidence;
    private String heatmapUrl;
    private Map<String, Object> features;
    private List<String> suggestions;
    private String modelVersion;
    private Integer inferenceMs;
}
