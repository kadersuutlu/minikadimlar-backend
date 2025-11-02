package com.juniorscenter.minikadimlar.service.dtos.responses.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {}
