package com.server.tonguediagnosisjavabackend.service;

import com.server.tonguediagnosisjavabackend.entity.User;

public interface JwtService {
    String generateToken(User user);
    String generateAnonymousToken();
    long getExpirationTime();
}
