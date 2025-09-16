package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.dto.ConsentRequest;
import com.server.tonguediagnosisjavabackend.entity.ConsentRecord;

public interface ConsentService {

    ConsentRecord recordConsent(Long userId, ConsentRequest request, String ipAddress);

    String getDisclaimer();
}
