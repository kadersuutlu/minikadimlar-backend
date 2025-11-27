package com.juniorscenter.minikadimlar.service.dtos.responses.event;

import java.util.List;

public record ReminderListResponse(
        Long babyId,
        List<ReminderResponse> data
) {
}
