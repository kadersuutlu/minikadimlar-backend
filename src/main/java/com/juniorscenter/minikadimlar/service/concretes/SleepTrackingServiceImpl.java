package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.repository.SleepTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.SleepTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.CreateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.StartSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.UpdateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import com.juniorscenter.minikadimlar.service.mappers.SleepTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.SleepTrackingRules;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import com.juniorscenter.minikadimlar.entity.SleepTracking;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@Service
public class SleepTrackingServiceImpl implements SleepTrackingService {
    private final SleepTrackingRules sleepTrackingRules;
    private final SleepTrackingMapper sleepTrackingMapper;
    private final SleepTrackingRepository sleepTrackingRepository;
    private final MessageSource messageSource;

    public SleepTrackingServiceImpl(SleepTrackingRules sleepTrackingRules, SleepTrackingMapper sleepTrackingMapper, SleepTrackingRepository sleepTrackingRepository, MessageSource messageSource) {
        this.sleepTrackingRules = sleepTrackingRules;
        this.sleepTrackingMapper = sleepTrackingMapper;
        this.sleepTrackingRepository = sleepTrackingRepository;
        this.messageSource = messageSource;
    }


    @Override
    public SleepTrackingResponse addSleepTrackingManuel(CreateSleepTrackingRequest request) {
        sleepTrackingRules.checkIfEndDateAfterStartDate(
                request.startedAt() == null ? null : java.util.Date.from(request.startedAt()),
                request.endedAt() == null ? null : java.util.Date.from(request.endedAt())
        );

        SleepTracking entity = sleepTrackingMapper.sleepTrackingFromCreateRequest(request);

        SleepTracking saved = sleepTrackingRepository.save(entity);

        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public SleepTrackingResponse startSleepTracking(StartSleepTrackingRequest request) {
        SleepTracking entity = sleepTrackingMapper.sleepTrackingFromStartRequest(request);
        SleepTracking saved = sleepTrackingRepository.save(entity);

        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public SleepTrackingResponse endSleepTracking(UpdateSleepTrackingRequest request) {
        SleepTracking entity = sleepTrackingRules.checkIfSleepTrackingExists(request.id());

        sleepTrackingRules.checkIfEndDateAfterStartDate(
                entity.getStartedAt(),
                request.endedAt() == null ? null : Date.from(request.endedAt())
        );

        sleepTrackingMapper.updateSleepSessionFromRequest(request, entity);

        SleepTracking saved = sleepTrackingRepository.save(entity);

        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public List<SleepTrackingListResponse> getSleepTrackingListByBabyId(Long babyId) {
        sleepTrackingRules.checkIfBabyHasSleepRecords(babyId);

        List<SleepTracking> sessions = sleepTrackingRepository.findByBabyId(babyId);
        List<SleepTrackingResponse> sessionResponses = sleepTrackingMapper.toResponseList(sessions);

        return List.of(new SleepTrackingListResponse(babyId, sessionResponses));
    }

    @Override
    public List<SleepTrackingListResponse> getSleepTrackingListByBabyIdAndDate(Long babyId, Date date) {
        sleepTrackingRules.checkIfBabyHasSleepRecords(babyId);

        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime startZdt = date.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
        ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<SleepTracking> allSessions = sleepTrackingRepository.findByBabyId(babyId);

        List<SleepTrackingResponse> clippedResponses = sleepTrackingRules.clipSessionsToDay(allSessions, startOfDay, endOfDay);

        return List.of(new SleepTrackingListResponse(babyId, clippedResponses));
    }



    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

}
