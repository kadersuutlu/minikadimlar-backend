package com.juniorscenter.minikadimlar.service.dtos.responses;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {}
