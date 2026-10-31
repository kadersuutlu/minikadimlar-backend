package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendVerificationCodeRequest(
        @NotBlank(message = "{user.email.required}")
        @Email(message = "{validation.email}")
        String email
) {}
