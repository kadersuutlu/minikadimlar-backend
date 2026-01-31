package com.juniorscenter.minikadimlar.service.dtos.responses.event;

import com.juniorscenter.minikadimlar.entity.enums.EventType;

import java.util.Date;

public record EventResponse(
        Long id,
        Long babyId,
        EventType eventType,
        String title,
        String notes,
        Date date
) {
}
