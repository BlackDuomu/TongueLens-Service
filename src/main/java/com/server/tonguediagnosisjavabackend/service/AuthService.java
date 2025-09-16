package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.common.ErrorCode;
import com.server.tonguediagnosisjavabackend.dto.LoginRequest;
import com.server.tonguediagnosisjavabackend.dto.LoginResponse;
import com.server.tonguediagnosisjavabackend.dto.RegisterRequest;
import com.server.tonguediagnosisjavabackend.entity.User;
import com.server.tonguediagnosisjavabackend.exception.BusinessException;
import com.server.tonguediagnosisjavabackend.repository.UserRepository;
import com.server.tonguediagnosisjavabackend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwt;

    public void register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户名已存在");
        }
        User u = User.builder()
                .username(req.getUsername())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role("USER")
                .status("ACTIVE")
                .build();
        userRepository.save(u);
    }

    public LoginResponse login(LoginRequest req) {
        User u = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_ERROR, "用户名或密码错误"));
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_ERROR, "用户名或密码错误");
        }
        String token = jwt.generateToken(u.getId(), u.getUsername(), u.getRole());
        return new LoginResponse(token, jwt.getExpireAtEpochSeconds());
    }
}
