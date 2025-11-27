package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public interface CalendarService {
    CalendarDayResponse getDay(Long babyId, Date date);
}
