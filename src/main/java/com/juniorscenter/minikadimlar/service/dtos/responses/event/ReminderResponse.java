package com.juniorscenter.minikadimlar.service.dtos.responses.event;

import java.util.Date;

public record ReminderResponse(
        Long id,
        Long babyId,
        String title,
        String notes,
        Date date
) {
}
