package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.dto.ReportDTO;
import com.server.tonguediagnosisjavabackend.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReportService {

    Report generateReport(Long userId, Long tongueImageId);

    ReportDTO findById(Long userId, Long reportId);

    Page<ReportDTO> findByUserId(Long userId, Pageable pageable);

    byte[] generatePdf(Long userId, Long reportId);
}
