package com.juniorscenter.minikadimlar.service.dtos.requests.notification;

import jakarta.validation.constraints.NotBlank;

public record RegisterDeviceTokenRequest(
        @NotBlank String token,
        @NotBlank String platform
) {
}
