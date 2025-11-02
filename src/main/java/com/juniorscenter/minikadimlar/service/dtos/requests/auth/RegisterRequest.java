package com.juniorscenter.minikadimlar.service.dtos.requests.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "{user.username.required}")
        @Size(min = 3, max = 50, message = "{validation.size}")
        String userName,

        @NotBlank(message = "{user.email.required}")
        @Email(message = "{validation.email}")
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|net|org|edu|gov|tr)$", message = "{validation.email}")
        String email,

        @NotBlank(message = "{user.password.required}")
        @Size(min = 6, max = 64, message = "{validation.size}")
        String password,

        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "{validation.phone}")
        String phoneNumber) {
}
