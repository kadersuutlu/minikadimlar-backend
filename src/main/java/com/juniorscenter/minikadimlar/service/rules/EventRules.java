package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.repository.EventRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EventRules {
    private final MessageSource messageSource;
    private final EventRepository eventRepository;

    public EventRules(MessageSource messageSource, EventRepository eventRepository) {
        this.messageSource = messageSource;
        this.eventRepository = eventRepository;
    }

    public void checkIfEventExists(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new NotFoundException(msg("event.notFound"));
        }
    }


    public void checkIfEventBelongsToBaby(Long eventId, Long babyId) {
        if (!eventRepository.existsByIdAndBabyId(eventId, babyId)) {
            throw new NotFoundException(msg("event.notBelongsToBaby"));
        }
    }

    public void checkForConflictingEvents(Long babyId, Date date, Long excludeEventId) {
        boolean hasConflict = eventRepository.existsByBabyIdAndDate(
                babyId,
                date,
                excludeEventId
        );

        if (hasConflict) {
            throw new BusinessException(msg("event.timeConflict"));
        }
    }


    public void checkIfNoAppointmentsForDate(List<?> data) {
        if (data == null || data.isEmpty()) {
            throw new BusinessException(msg("event.noAppointmentsForDate"));
        }
    }

    public void checkIfNoRemindersForDate(List<?> data) {
        if (data == null || data.isEmpty()) {
            throw new BusinessException(msg("event.noRemindersForDate"));
        }
    }

    public void checkIfDateIsNotInPast(Date date) {
        if (date == null) {
            throw new BusinessException(msg("validation.invalid"));
        }
        Date now = new Date();
        if (date.before(now)) {
            throw new BusinessException(msg("event.pastDateNotAllowed"));
        }
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());}
}
