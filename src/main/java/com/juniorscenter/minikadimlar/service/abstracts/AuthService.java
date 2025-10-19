package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(String refreshToken);
}
