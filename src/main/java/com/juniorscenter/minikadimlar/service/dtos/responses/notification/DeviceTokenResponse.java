package com.juniorscenter.minikadimlar.service.dtos.responses.notification;

import java.time.LocalDateTime;

public record DeviceTokenResponse(
        Long id,
        String provider,
        String token,
        String platform,
        boolean active,
        LocalDateTime lastSeenAt
) {
}
