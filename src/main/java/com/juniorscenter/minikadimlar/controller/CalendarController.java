package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.service.abstracts.CalendarService;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {
    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/babies/{babyId}/by-date")
    public ResponseEntity<CalendarDayResponse> getCalendarDay(
            @PathVariable Long babyId,
            @RequestParam String date
    ){
        LocalDate localDate = parseDateFlexible(date);
        ZonedDateTime zdt = localDate.atStartOfDay(AppTime.ZONE);
        Date queryDate = Date.from(zdt.toInstant());
        CalendarDayResponse response = calendarService.getDay(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private LocalDate parseDateFlexible(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {}
        try {
            DateTimeFormatter trFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            return LocalDate.parse(value, trFmt);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-dd or dd.MM.yyyy");
        }
    }
}
