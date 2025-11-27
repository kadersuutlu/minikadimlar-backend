package com.juniorscenter.minikadimlar.service.dtos.responses.calendar;

import java.util.Date;
import java.util.List;

public record CalendarDayResponse(
        Long babyId,
        Date date,
        List<CalendarItem> items
) {}
