package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "{auth.token.required}")
        String token,
        @NotBlank(message = "{user.password.required}")
        @Size(min = 6, max = 64, message = "{validation.size}")
        String newPassword,
        @NotBlank(message = "{user.password.required}")
        @Size(min = 6, max = 64, message = "{validation.size}")
        String confirmPassword
) {}
