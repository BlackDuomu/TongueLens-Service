package com.server.tonguediagnosisjavabackend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.server.tonguediagnosisjavabackend.common.ErrorCode;
import com.server.tonguediagnosisjavabackend.dto.AiAnalyzeRequest;
import com.server.tonguediagnosisjavabackend.dto.AiResultDTO;
import com.server.tonguediagnosisjavabackend.entity.AiCallLog;
import com.server.tonguediagnosisjavabackend.exception.BusinessException;
import com.server.tonguediagnosisjavabackend.repository.AiCallLogRepository;
import com.server.tonguediagnosisjavabackend.service.AiGatewayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiGatewayServiceImpl implements AiGatewayService {

    private final AiCallLogRepository aiCallLogRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.base-url:http://localhost:9000}")
    private String aiBaseUrl;

    @Value("${ai.timeout-seconds:5}")
    private int timeoutSeconds;

    @Override
    public AiResultDTO analyze(AiAnalyzeRequest request) {
        long startTime = System.currentTimeMillis();
        AiCallLog callLog = AiCallLog.builder()
                .requestId(request.getRequestId())
                .imageId(request.getImageId())
                .createdAt(LocalDateTime.now())
                .build();

        try {
            log.info("使用本地固定文案模拟AI分析，请求ID: {}, 图片ID: {}", request.getRequestId(), request.getImageId());

            // 以固定文案替代真实AI回复（需求约定）
            AiResultDTO result = AiResultDTO.builder()
                    .bodyType("气虚")
                    .confidence(0.87)
                    .heatmapUrl(null)
                    .features(new HashMap<String, Object>() {{
                        put("fissure_score", 0.4);
                        put("toothmark_score", 0.7);
                    }})
                    .suggestions(List.of("建议保持充足睡眠", "注意饮食清淡"))
                    .modelVersion("mock-1.0.0")
                    .inferenceMs((int) (System.currentTimeMillis() - startTime))
                    .build();

            long duration = System.currentTimeMillis() - startTime;
            callLog.setDurationMs((int) duration);
            callLog.setSuccess(true);
            callLog.setCode("SUCCESS");

            return result;
        } catch (Exception e) {
            log.error("模拟AI分析失败，请求ID: {}, 错误: {}", request.getRequestId(), e.getMessage(), e);
            long duration = System.currentTimeMillis() - startTime;
            callLog.setDurationMs((int) duration);
            callLog.setSuccess(false);
            callLog.setCode(e.getClass().getSimpleName());
            callLog.setErrorMessage(e.getMessage());
            throw new BusinessException(ErrorCode.AI_ANALYSIS_FAILED, "AI分析失败: " + e.getMessage());
        } finally {
            aiCallLogRepository.save(callLog);
        }
    }
}
