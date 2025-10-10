package com.server.tonguediagnosisjavabackend.service.impl;

import com.server.tonguediagnosisjavabackend.dto.LoginRequest;
import com.server.tonguediagnosisjavabackend.dto.LoginResponse;
import com.server.tonguediagnosisjavabackend.dto.RegisterRequest;
import com.server.tonguediagnosisjavabackend.entity.User;
import com.server.tonguediagnosisjavabackend.repository.UserRepository;
import com.server.tonguediagnosisjavabackend.security.JwtTokenProvider;
import com.server.tonguediagnosisjavabackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtService;

    @Override
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .status("ACTIVE")
                .build();

        return userRepository.save(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("密码错误");
        }

        String token = jwtService.generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .expiresIn(jwtService.getExpirationTime())
                .build();
    }

    @Override
    public LoginResponse anonymousLogin() {
        String anonymousToken = jwtService.generateAnonymousToken();

        return LoginResponse.builder()
                .token(anonymousToken)
                .userId(0L)
                .username("anonymous")
                .role("ANONYMOUS")
                .expiresIn(jwtService.getExpirationTime())
                .build();
    }
}