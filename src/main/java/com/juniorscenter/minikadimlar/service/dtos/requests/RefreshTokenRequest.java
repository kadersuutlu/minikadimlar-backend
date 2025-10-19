package com.juniorscenter.minikadimlar.service.dtos.requests;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "{validation.required}") String refreshToken
) {}
