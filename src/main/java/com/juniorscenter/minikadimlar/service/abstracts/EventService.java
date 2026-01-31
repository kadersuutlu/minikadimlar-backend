package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateAppointmentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateReminderRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.UpdateEventRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.EventResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderResponse;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public interface EventService {
    AppointmentResponse createAppointment(CreateAppointmentRequest request);

    ReminderResponse createReminder(CreateReminderRequest request);

    AppointmentListResponse getAppointmentsByBabyId(Long babyId);

    AppointmentListResponse getAppointmentsByBabyIdAndDate(Long babyId, Date date);

    ReminderListResponse getRemindersByBabyId(Long babyId);

    ReminderListResponse getRemindersByBabyIdAndDate(Long babyId, Date date);

    EventResponse updateEvent(Long id, UpdateEventRequest request);

    void deleteEvent(Long id);
}
