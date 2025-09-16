package com.server.tonguediagnosisjavabackend.repository;

import com.server.tonguediagnosisjavabackend.entity.AiCallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AiCallLogRepository extends JpaRepository<AiCallLog, Long> {

}
