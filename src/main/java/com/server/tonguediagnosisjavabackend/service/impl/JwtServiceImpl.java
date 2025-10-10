package com.server.tonguediagnosisjavabackend.service.impl;

import com.server.tonguediagnosisjavabackend.entity.User;
import com.server.tonguediagnosisjavabackend.security.JwtTokenProvider;
import com.server.tonguediagnosisjavabackend.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public String generateToken(User user) {
        return jwtTokenProvider.generateToken(user);
    }

    @Override
    public long getExpirationTime() {
        return jwtTokenProvider.getExpirationTime();
    }
}
