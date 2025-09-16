package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.ConsentRequest;
import com.server.tonguediagnosisjavabackend.service.ConsentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ConsentService consentService;

    /**
     * 获取免责声明
     * 无需认证，任何用户都可以访问
     */
    @GetMapping("/disclaimer")
    public ResponseEntity<ApiResponse<String>> getDisclaimer() {
        String disclaimer = consentService.getDisclaimer();
        return ResponseEntity.ok(ApiResponse.success(disclaimer));
    }

    /**
     * 记录用户同意授权
     * 需要认证，记录用户的同意行为
     */
    @PostMapping("/consent")
    public ResponseEntity<ApiResponse<String>> recordConsent(
            @Valid @RequestBody ConsentRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        Long userId = authentication != null ? Long.valueOf(authentication.getName()) : null;
        String ipAddress = getClientIpAddress(httpRequest);

        consentService.recordConsent(userId, request, ipAddress);

        return ResponseEntity.ok(ApiResponse.success("同意记录已保存"));
    }

    /**
     * 获取用户的同意记录（可选功能，用于合规审计）
     */
    @GetMapping("/consent/history")
    public ResponseEntity<ApiResponse<Object>> getConsentHistory(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());

        // 此处可以调用service获取用户的同意历史记录
        // 当前版本可以返回简单的确认信息
        return ResponseEntity.ok(ApiResponse.success("用户同意记录查询功能待实现"));
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
