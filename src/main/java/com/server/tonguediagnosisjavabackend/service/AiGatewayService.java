package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.dto.AiAnalyzeRequest;
import com.server.tonguediagnosisjavabackend.dto.AiResultDTO;

public interface AiGatewayService {

    AiResultDTO analyze(AiAnalyzeRequest request);
}