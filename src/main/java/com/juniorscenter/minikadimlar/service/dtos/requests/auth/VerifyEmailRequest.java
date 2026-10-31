package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyEmailRequest(
        @NotBlank(message = "{user.email.required}")
        @Email(message = "{validation.email}")
        String email,

        @NotBlank(message = "{auth.verification.code.required}")
        @Pattern(regexp = "^[0-9]{6}$", message = "{auth.verification.code.format}")
        String code
) {}
