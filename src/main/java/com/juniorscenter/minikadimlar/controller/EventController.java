package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.service.abstracts.EventService;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateAppointmentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateReminderRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.UpdateEventRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.EventResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderResponse;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;
    private final MessageSource messageSource;

    public EventController(EventService eventService, MessageSource messageSource) {
        this.eventService = eventService;
        this.messageSource = messageSource;
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> createAppointment(@RequestBody @Valid CreateAppointmentRequest request) {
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
        Date queryDate = toAppStartOfDay(date);
        AppointmentListResponse response = eventService.getAppointmentsByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/reminders")
    public ResponseEntity<ReminderResponse> createReminder(@RequestBody @Valid CreateReminderRequest request) {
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
        Date queryDate = toAppStartOfDay(date);
        ReminderListResponse response = eventService.getRemindersByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @RequestBody @Valid UpdateEventRequest request
    ) {
        EventResponse response = eventService.updateEvent(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private Date toAppStartOfDay(String value) {
        LocalDate localDate = parseDateFlexible(value);
        ZonedDateTime zdt = localDate.atStartOfDay(AppTime.ZONE);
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
            throw new BusinessException(msg("validation.invalid"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
