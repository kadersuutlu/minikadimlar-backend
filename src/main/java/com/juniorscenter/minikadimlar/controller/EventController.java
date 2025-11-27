package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.EventService;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateAppointmentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateReminderRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> createAppointment(@RequestBody CreateAppointmentRequest request) {
        AppointmentResponse response = eventService.createAppointment(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/appointments/babies/{babyId}")
    public ResponseEntity<AppointmentListResponse> getAppointmentsByBaby(@PathVariable Long babyId) {
        AppointmentListResponse response = eventService.getAppointmentsByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/appointments/babies/{babyId}/by-date")
    public ResponseEntity<AppointmentListResponse> getAppointmentsByBabyAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ) {
        Date queryDate = toUtcStartOfDay(date);
        AppointmentListResponse response = eventService.getAppointmentsByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/reminders")
    public ResponseEntity<ReminderResponse> createReminder(@RequestBody CreateReminderRequest request) {
        ReminderResponse response = eventService.createReminder(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/reminders/babies/{babyId}")
    public ResponseEntity<ReminderListResponse> getRemindersByBaby(@PathVariable Long babyId) {
        ReminderListResponse response = eventService.getRemindersByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/reminders/babies/{babyId}/by-date")
    public ResponseEntity<ReminderListResponse> getRemindersByBabyAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ) {
        Date queryDate = toUtcStartOfDay(date);
        ReminderListResponse response = eventService.getRemindersByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private Date toUtcStartOfDay(String value) {
        LocalDate localDate = parseDateFlexible(value);
        ZoneId zone = ZoneId.of("UTC");
        ZonedDateTime zdt = localDate.atStartOfDay(zone);
        return Date.from(zdt.toInstant());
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
