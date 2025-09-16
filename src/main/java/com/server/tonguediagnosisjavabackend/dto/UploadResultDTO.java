package com.server.tonguediagnosisjavabackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResultDTO {

    private Long imageId;
    private String objectUrl;
    private String originalName;
    private Long fileSize;
    private String uploadedAt;
}
