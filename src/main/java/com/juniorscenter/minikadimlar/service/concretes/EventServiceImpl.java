package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.entity.enums.EventType;
import com.juniorscenter.minikadimlar.repository.EventRepository;
import com.juniorscenter.minikadimlar.service.abstracts.EventService;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateAppointmentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateReminderRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderResponse;
import com.juniorscenter.minikadimlar.service.mappers.AppointmentMapper;
import com.juniorscenter.minikadimlar.service.mappers.ReminderMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.EventRules;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final AppointmentMapper appointmentMapper;
    private final ReminderMapper reminderMapper;
    private final BabyBusinessRules babyBusinessRules;
    private final EventRules eventRules;

    public EventServiceImpl(EventRepository eventRepository,
                            AppointmentMapper appointmentMapper,
                            ReminderMapper reminderMapper,
                            BabyBusinessRules babyBusinessRules,
                            EventRules eventRules) {
        this.eventRepository = eventRepository;
        this.appointmentMapper = appointmentMapper;
        this.reminderMapper = reminderMapper;
        this.babyBusinessRules = babyBusinessRules;
        this.eventRules = eventRules;
    }

    @Override
    public AppointmentResponse createAppointment(CreateAppointmentRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        eventRules.checkIfDateIsNotInPast(request.date());

        eventRules.checkForConflictingEvents(request.babyId(), request.date(), null);

        Event entity = appointmentMapper.toEntity(request);

        Event saved = eventRepository.save(entity);
        return appointmentMapper.toResponse(saved);
    }

    @Override
    public ReminderResponse createReminder(CreateReminderRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        eventRules.checkIfDateIsNotInPast(request.date());

        eventRules.checkForConflictingEvents(request.babyId(), request.date(), null);

        Event entity = reminderMapper.toEntity(request);
        entity.setBaby(baby);

        Event saved = eventRepository.save(entity);
        return reminderMapper.toResponse(saved);
    }

    @Override
    public AppointmentListResponse getAppointmentsByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);
        List<Event> events = eventRepository.findByBabyIdAndEventType(babyId, EventType.APPOINTMENT);
        List<AppointmentResponse> data = events.stream()
                .map(appointmentMapper::toResponse)
                .collect(Collectors.toList());
        return new AppointmentListResponse(babyId, data);
    }

    @Override
    public AppointmentListResponse getAppointmentsByBabyIdAndDate(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        java.time.ZoneId zone = java.time.ZoneId.of("UTC");
        java.time.ZonedDateTime startZdt = date.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
        java.time.ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<Event> events = eventRepository.findByBabyIdAndEventTypeAndDateBetween(
                babyId, EventType.APPOINTMENT, startOfDay, endOfDay);
        List<AppointmentResponse> data = events.stream()
                .map(appointmentMapper::toResponse)
                .collect(Collectors.toList());
        return new AppointmentListResponse(babyId, data);
    }

    @Override
    public ReminderListResponse getRemindersByBabyId(Long babyId) {
        babyBusinessRules.checkIfBabyExists(babyId);
        List<Event> events = eventRepository.findByBabyIdAndEventType(babyId, EventType.REMINDER);
        List<ReminderResponse> data = events.stream()
                .map(reminderMapper::toResponse)
                .collect(Collectors.toList());
        return new ReminderListResponse(babyId, data);
    }

    @Override
    public ReminderListResponse getRemindersByBabyIdAndDate(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);
        java.time.ZoneId zone = java.time.ZoneId.of("UTC");
        java.time.ZonedDateTime startZdt = date.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
        java.time.ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<Event> events = eventRepository.findByBabyIdAndEventTypeAndDateBetween(
                babyId, EventType.REMINDER, startOfDay, endOfDay);
        List<ReminderResponse> data = events.stream()
                .map(reminderMapper::toResponse)
                .collect(Collectors.toList());
        return new ReminderListResponse(babyId, data);
    }

    @Override
    public void deleteEvent(Long id) {
        eventRules.checkIfEventExists(id);
        Event entity = eventRepository.findById(id).orElseThrow();
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        eventRepository.delete(entity);
    }
}
