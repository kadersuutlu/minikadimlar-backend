package com.juniorscenter.minikadimlar.service.dtos.responses.notification;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String body,
        String type,
        String data,
        boolean read,
        LocalDateTime createdAt
) {
}
