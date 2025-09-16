package com.server.tonguediagnosisjavabackend.repository;

import com.server.tonguediagnosisjavabackend.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    Page<Report> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Report findByUserIdAndId(Long userId, Long id);
}
