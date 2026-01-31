package com.juniorscenter.minikadimlar.service.dtos.responses.calendar;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CalendarItem(
        CalendarCategory category,
        List<String> lines,
        List<CalendarEventDetail> events
) {}
