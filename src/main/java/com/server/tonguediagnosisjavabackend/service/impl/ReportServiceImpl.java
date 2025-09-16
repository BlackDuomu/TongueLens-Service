package com.server.tonguediagnosisjavabackend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.server.tonguediagnosisjavabackend.common.ErrorCode;
import com.server.tonguediagnosisjavabackend.dto.AiAnalyzeRequest;
import com.server.tonguediagnosisjavabackend.dto.AiResultDTO;
import com.server.tonguediagnosisjavabackend.dto.ReportDTO;
import com.server.tonguediagnosisjavabackend.entity.Report;
import com.server.tonguediagnosisjavabackend.entity.TongueImage;
import com.server.tonguediagnosisjavabackend.exception.BusinessException;
import com.server.tonguediagnosisjavabackend.repository.ReportRepository;
import com.server.tonguediagnosisjavabackend.service.AiGatewayService;
import com.server.tonguediagnosisjavabackend.service.ReportService;
import com.server.tonguediagnosisjavabackend.service.TongueImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final TongueImageService tongueImageService;
    private final AiGatewayService aiGatewayService;
    private final ObjectMapper objectMapper;

    @Value("${app.model.version:v1.0}")
    private String modelVersion;

    @Override
    public Report generateReport(Long userId, Long tongueImageId) {
        TongueImage image = tongueImageService.findById(tongueImageId);

        // 验证权限
        if (!image.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED, "无权限访问该图片");
        }

        // 构建AI分析请求
        AiAnalyzeRequest aiRequest = AiAnalyzeRequest.builder()
                .imageId(tongueImageId)
                .imageUrl(image.getObjectUrl())
                .requestId(UUID.randomUUID().toString())
                .build();

        // 调用AI分析服务
        AiResultDTO aiResult = aiGatewayService.analyze(aiRequest);

        try {
            // 构建报告
            Report report = Report.builder()
                    .userId(userId)
                    .tongueImageId(tongueImageId)
                    .bodyType(aiResult.getBodyType())
                    .confidence(aiResult.getConfidence())
                    .suggestionsJson(objectMapper.writeValueAsString(aiResult.getSuggestions()))
                    .heatmapUrl(aiResult.getHeatmapUrl())
                    .aiRawJson(objectMapper.writeValueAsString(aiResult))
                    .status("COMPLETED")
                    .modelVersion(modelVersion)
                    .createdAt(LocalDateTime.now())
                    .build();

            Report saved = reportRepository.save(report);
            log.info("报告生成成功: userId={}, reportId={}, tongueImageId={}", userId, saved.getId(), tongueImageId);

            return saved;

        } catch (Exception e) {
            log.error("报告生成失败: userId={}, tongueImageId={}, 错误: {}", userId, tongueImageId, e.getMessage(), e);
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "报告生成失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDTO findById(Long userId, Long reportId) {
        Report report = reportRepository.findByUserIdAndId(userId, reportId);
        if (report == null) {
            throw new BusinessException(ErrorCode.REPORT_NOT_FOUND);
        }
        return convertToDTO(report);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportDTO> findByUserId(Long userId, Pageable pageable) {
        return reportRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::convertToDTO);
    }

    @Override
    public byte[] generatePdf(Long userId, Long reportId) {
        Report report = reportRepository.findByUserIdAndId(userId, reportId);
        if (report == null) {
            throw new BusinessException(ErrorCode.REPORT_NOT_FOUND);
        }

        // TODO: 实现PDF生成逻辑，可使用iText或其他PDF库
        // 目前返回空数组作为占位符
        log.warn("PDF生成功能尚未实现: reportId={}", reportId);
        return new byte[0];
    }

    private ReportDTO convertToDTO(Report report) {
        ReportDTO.ReportDTOBuilder builder = ReportDTO.builder()
                .id(report.getId())
                .userId(report.getUserId())
                .tongueImageId(report.getTongueImageId())
                .bodyType(report.getBodyType())
                .confidence(report.getConfidence())
                .heatmapUrl(report.getHeatmapUrl())
                .pdfUrl(report.getPdfUrl())
                .status(report.getStatus())
                .modelVersion(report.getModelVersion())
                .createdAt(report.getCreatedAt().toString());

        // 解析suggestions JSON
        try {
            if (report.getSuggestionsJson() != null) {
                java.util.List<String> suggestions = objectMapper.readValue(
                        report.getSuggestionsJson(),
                        objectMapper.getTypeFactory().constructCollectionType(java.util.List.class, String.class)
                );
                builder.suggestions(suggestions);
            }
        } catch (Exception e) {
            log.warn("解析建议JSON失败: reportId={}, 错误: {}", report.getId(), e.getMessage());
        }

        return builder.build();
    }
}
