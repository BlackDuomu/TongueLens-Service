package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.AiAnalyzeRequest;
import com.server.tonguediagnosisjavabackend.dto.AiResultDTO;
import com.server.tonguediagnosisjavabackend.dto.ReportDTO;
import com.server.tonguediagnosisjavabackend.entity.Report;
import com.server.tonguediagnosisjavabackend.service.AiGatewayService;
import com.server.tonguediagnosisjavabackend.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
public class AiController {

    private final AiGatewayService aiGatewayService;
    private final ReportService reportService;

    /**
     * 发起AI分析
     * 根据舌象图片进行体质分析
     */
    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<ReportDTO>> analyze(
            @Valid @RequestBody AiAnalyzeRequest request,
            Authentication authentication) {

        Long userId = Long.parseLong(authentication.getName());

        try {
            log.info("用户 {} 发起AI分析请求，图片ID: {}", userId, request.getImageId());

            // 调用报告服务生成报告，返回Report实体
            Report report = reportService.generateReport(userId, request.getImageId());

            // 将Report实体转换为ReportDTO
            ReportDTO reportDTO = reportService.findById(userId, report.getId());

            log.info("用户 {} 的AI分析完成，报告ID: {}", userId, report.getId());

            return ResponseEntity.ok(ApiResponse.success(reportDTO));

        } catch (Exception e) {
            log.error("AI分析失败，用户ID: {}, 图片ID: {}, 错误: {}",
                     userId, request.getImageId(), e.getMessage(), e);

            // 根据异常类型返回不同的错误码
            if (e.getMessage().contains("timeout")) {
                return ResponseEntity.ok(ApiResponse.error(5001, "AI服务响应超时，请稍后再试"));
            } else if (e.getMessage().contains("image not found")) {
                return ResponseEntity.ok(ApiResponse.error(3002, "图片不存在或无权访问"));
            } else if (e.getMessage().contains("无权限访问")) {
                return ResponseEntity.ok(ApiResponse.error(3001, "无权访问该资源"));
            } else {
                return ResponseEntity.ok(ApiResponse.error(5000, "AI分析服务暂时不可用，请稍后再试"));
            }
        }
    }

    /**
     * 获取AI分析状态（为异步分析预留）
     * 当前版本为同步分析，此接口为扩展预留
     */
    @GetMapping("/analyze/{requestId}/status")
    public ResponseEntity<ApiResponse<String>> getAnalyzeStatus(
            @PathVariable String requestId,
            Authentication authentication) {

        // 当前版本直接返回完成状态
        // 后续可扩展为真正的异步状态查询
        return ResponseEntity.ok(ApiResponse.success("COMPLETED"));
    }
}
