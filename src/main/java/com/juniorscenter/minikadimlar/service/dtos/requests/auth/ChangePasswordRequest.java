package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "{auth.current.password.required}")
        String currentPassword,
        @NotBlank(message = "{auth.new.password.required}")
        String newPassword,
        @NotBlank(message = "{auth.confirm.password.required}")
        String confirmPassword
) {}
