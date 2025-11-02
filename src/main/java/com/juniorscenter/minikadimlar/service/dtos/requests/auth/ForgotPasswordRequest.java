package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @Email(message = "{validation.email}")
        @NotBlank(message = "{user.email.required}")
        String email
) {}
