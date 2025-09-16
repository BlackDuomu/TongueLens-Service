package com.server.tonguediagnosisjavabackend.repository;

import com.server.tonguediagnosisjavabackend.entity.ConsentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsentRecordRepository extends JpaRepository<ConsentRecord, Long> {

}