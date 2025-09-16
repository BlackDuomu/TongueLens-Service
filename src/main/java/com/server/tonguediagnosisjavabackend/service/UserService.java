package com.server.tonguediagnosisjavabackend.service;


import com.server.tonguediagnosisjavabackend.dto.LoginRequest;
import com.server.tonguediagnosisjavabackend.dto.LoginResponse;
import com.server.tonguediagnosisjavabackend.dto.RegisterRequest;
import com.server.tonguediagnosisjavabackend.entity.User;

public interface UserService {

    User register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse anonymousLogin();

    User findById(Long id);

    User findByUsername(String username);
}
