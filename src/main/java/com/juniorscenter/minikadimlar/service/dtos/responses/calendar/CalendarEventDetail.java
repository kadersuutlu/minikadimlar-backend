package com.juniorscenter.minikadimlar.service.dtos.responses.calendar;

import com.juniorscenter.minikadimlar.entity.enums.EventType;

import java.util.Date;

public record CalendarEventDetail(
        Long id,
        EventType eventType,
        String title,
        String notes,
        Date date
) {
}
