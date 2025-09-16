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
public class AiAnalyzeRequest {

    private Long imageId;
    private String imageUrl;
    private String imageBase64;
    private String requestId;
    private Map<String, Object> options;
}
