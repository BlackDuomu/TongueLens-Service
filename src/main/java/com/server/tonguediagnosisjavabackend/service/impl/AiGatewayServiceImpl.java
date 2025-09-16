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

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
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
            log.info("开始AI分析，requestId: {}, imageId: {}", request.getRequestId(), request.getImageId());

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("image_url", request.getImageUrl());
            requestBody.put("image_base64", request.getImageBase64());
            requestBody.put("request_id", request.getRequestId());

            Map<String, Object> options = request.getOptions();
            if (options == null) {
                options = new HashMap<>();
                options.put("explain", true);
            }
            requestBody.put("options", options);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 调用AI服务
            String url = aiBaseUrl + "/predict";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();

                // 检查是否有错误
                if (responseBody.containsKey("error_code")) {
                    String errorCode = (String) responseBody.get("error_code");
                    String message = (String) responseBody.get("message");

                    // 根据AI服务的错误码决定使用哪个ErrorCode
                    if ("MODEL_TIMEOUT".equals(errorCode)) {
                        throw new BusinessException(ErrorCode.AI_SERVICE_TIMEOUT, "AI服务超时: " + message);
                    } else {
                        throw new BusinessException(ErrorCode.AI_ANALYSIS_FAILED, "AI服务返回错误: " + errorCode + " - " + message);
                    }
                }

                // 转换响应为DTO
                AiResultDTO result = convertToAiResultDTO(responseBody);

                long duration = System.currentTimeMillis() - startTime;
                callLog.setDurationMs((int) duration);
                callLog.setSuccess(true);
                callLog.setCode("SUCCESS");

                log.info("AI分析成功，requestId: {}, 耗时: {}ms", request.getRequestId(), duration);

                return result;
            } else {
                throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR, "AI服务响应异常: " + response.getStatusCode());
            }

        } catch (BusinessException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("AI分析失败，requestId: {}, 错误: {}", request.getRequestId(), e.getMessage(), e);

            long duration = System.currentTimeMillis() - startTime;
            callLog.setDurationMs((int) duration);
            callLog.setSuccess(false);
            callLog.setCode(e.getClass().getSimpleName());

            throw new BusinessException(ErrorCode.AI_ANALYSIS_FAILED, "AI分析失败: " + e.getMessage());
        } finally {
            // 保存调用日志
            aiCallLogRepository.save(callLog);
        }
    }

    private AiResultDTO convertToAiResultDTO(Map<String, Object> responseBody) {
        return AiResultDTO.builder()
                .bodyType((String) responseBody.get("body_type"))
                .confidence(getDoubleValue(responseBody.get("confidence")))
                .heatmapUrl((String) responseBody.get("heatmap_url"))
                .features((Map<String, Object>) responseBody.get("features"))
                .suggestions((java.util.List<String>) responseBody.get("suggestions"))
                .modelVersion((String) responseBody.get("model_version"))
                .inferenceMs(getIntegerValue(responseBody.get("inference_ms")))
                .build();
    }

    private Double getDoubleValue(Object value) {
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    private Integer getIntegerValue(Object value) {
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }
}
