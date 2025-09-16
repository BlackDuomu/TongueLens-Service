package com.server.tonguediagnosisjavabackend.service.impl;

import com.server.tonguediagnosisjavabackend.dto.ConsentRequest;
import com.server.tonguediagnosisjavabackend.entity.ConsentRecord;
import com.server.tonguediagnosisjavabackend.repository.ConsentRecordRepository;
import com.server.tonguediagnosisjavabackend.service.ConsentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ConsentServiceImpl implements ConsentService {

    private final ConsentRecordRepository consentRecordRepository;

    @Override
    public ConsentRecord recordConsent(Long userId, ConsentRequest request, String ipAddress) {
        ConsentRecord record = ConsentRecord.builder()
                .userId(userId)
                .consentType(request.getConsentType())
                .version(request.getVersion())
                .accepted(request.getAccepted())
                .ipAddress(ipAddress)
                .build();

        return consentRecordRepository.save(record);
    }

    @Override
    public String getDisclaimer() {
        return "本系统提供的中医体质分析仅供参考，不能替代专业医师的诊断和治疗建议。请在使用前仔细阅读并同意相关条款。";
    }
}
