package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.SleepTracking;
import com.juniorscenter.minikadimlar.repository.SleepTrackingRepository;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class SleepTrackingRules {

    private final SleepTrackingRepository sleepTrackingRepository;
    private final MessageSource messageSource;

    public SleepTrackingRules(SleepTrackingRepository sleepTrackingRepository, MessageSource messageSource) {
        this.sleepTrackingRepository = sleepTrackingRepository;
        this.messageSource = messageSource;
    }

    public void checkIfEndDateAfterStartDate(Date startedAt, Date endedAt){
        if (startedAt == null || endedAt == null) {
            return;
        }
        if (endedAt.getTime() < startedAt.getTime()) {
            throw new BusinessException(msg("sleepTracking.end.before.start"));
        }
    }

    public SleepTracking checkIfSleepTrackingExists(Long id){
        return sleepTrackingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("sleepTracking.notFound")));
    }

    public void checkIfBabyHasSleepRecords(Long babyId) {
        boolean exists = sleepTrackingRepository.existsByBabyId(babyId);
        if (!exists) {
            throw new BusinessException(msg("sleepTracking.notFoundForBaby"));
        }
    }

    public void ensureNoOverlappingSleep(Long babyId, Instant startedAt, Instant endedAt) {

        List<SleepTracking> existing = sleepTrackingRepository.findByBabyId(babyId);

        for (SleepTracking s : existing) {

            Instant sStart = s.getStartedAt().toInstant();
            Instant sEnd = (s.getEndedAt() != null)
                    ? s.getEndedAt().toInstant()
                    : Instant.MAX;

            boolean overlaps = startedAt.isBefore(sEnd) && endedAt.isAfter(sStart);

            if (overlaps) {
                throw new BusinessException(msg("sleepTracking.overlap"));
            }
        }
    }

    public List<SleepTrackingResponse> clipSessionsToDay(List<SleepTracking> sessions, Date startOfDay, Date endOfDay) {
        return sessions.stream()
                .map(s -> {
                    Date sessionStart = s.getStartedAt();
                    Date sessionEnd = s.getEndedAt();
                    Date effectiveEnd = sessionEnd != null ? sessionEnd : endOfDay;

                    Date overlapStart = sessionStart.after(startOfDay) ? sessionStart : startOfDay;
                    Date overlapEnd = effectiveEnd.before(endOfDay) ? effectiveEnd : endOfDay;

                    if (overlapStart.before(overlapEnd)) {
                        long minutes = (overlapEnd.getTime() - overlapStart.getTime()) / (1000 * 60);
                        return new SleepTrackingResponse(
                                s.getId(),
                                overlapStart.toInstant(),
                                overlapEnd.toInstant(),
                                minutes
                        );
                    }
                    return null;
                })
                .filter(r -> r != null)
                .toList();
    }

    public void checkIfNoSleepRecordsForDate(List<SleepTrackingResponse> sessionsForDay) {
        if (sessionsForDay == null || sessionsForDay.isEmpty()) {
            throw new BusinessException(msg("sleepTracking.noRecordsForDate"));
        }
    }

    public void ensureNoActiveSleepForBaby(Long babyId) {
        boolean activeExists = sleepTrackingRepository.existsByBabyIdAndEndedAtIsNull(babyId);
        if (activeExists) {
            throw new BusinessException(msg("sleepTracking.active.exists"));
        }
    }

    public void ensureSleepNotAlreadyEnded(SleepTracking entity) {
        if (entity.getEndedAt() != null) {
            throw new BusinessException(msg("sleepTracking.alreadyEnded"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
