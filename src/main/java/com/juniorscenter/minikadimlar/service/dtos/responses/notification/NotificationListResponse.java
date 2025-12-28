package com.juniorscenter.minikadimlar.service.dtos.responses.notification;

import java.util.List;

public record NotificationListResponse(
        List<NotificationResponse> notifications
) {
}
