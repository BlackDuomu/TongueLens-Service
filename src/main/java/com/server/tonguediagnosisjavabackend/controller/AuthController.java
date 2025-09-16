package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.common.ApiResponse;
import com.server.tonguediagnosisjavabackend.dto.LoginRequest;
import com.server.tonguediagnosisjavabackend.dto.LoginResponse;
import com.server.tonguediagnosisjavabackend.dto.RegisterRequest;
import com.server.tonguediagnosisjavabackend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return ApiResponse.ok(null);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(authService.login(req));
    }
}
