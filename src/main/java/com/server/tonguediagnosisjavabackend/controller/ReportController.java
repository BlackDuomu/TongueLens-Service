package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.ReportDTO;
import com.server.tonguediagnosisjavabackend.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * 获取指定报告详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReportDTO>> getReport(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        ReportDTO report = reportService.findById(userId, id);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    /**
     * 获取用户报告列表（分页）
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Page<ReportDTO>>> getReports(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReportDTO> reports = reportService.findByUserId(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    /**
     * 导出PDF报告
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        byte[] pdfData = reportService.generatePdf(userId, id);

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=report-" + id + ".pdf")
                .body(pdfData);
    }
}