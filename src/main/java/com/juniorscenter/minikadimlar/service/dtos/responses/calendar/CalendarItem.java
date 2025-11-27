package com.juniorscenter.minikadimlar.service.dtos.responses.calendar;

import java.util.List;

public record CalendarItem(
        CalendarCategory category,
        List<String> lines
) {}
