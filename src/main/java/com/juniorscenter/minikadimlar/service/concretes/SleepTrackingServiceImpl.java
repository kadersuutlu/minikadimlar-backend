package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.repository.SleepTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.SleepTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.CreateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.StartSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.UpdateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import com.juniorscenter.minikadimlar.service.mappers.SleepTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.SleepTrackingRules;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import com.juniorscenter.minikadimlar.entity.SleepTracking;

import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service
public class SleepTrackingServiceImpl implements SleepTrackingService {
    private final SleepTrackingRules sleepTrackingRules;
    private final SleepTrackingMapper sleepTrackingMapper;
    private final SleepTrackingRepository sleepTrackingRepository;
    private final BabyBusinessRules babyBusinessRules;
    private final MessageSource messageSource;

    public SleepTrackingServiceImpl(SleepTrackingRules sleepTrackingRules, SleepTrackingMapper sleepTrackingMapper, SleepTrackingRepository sleepTrackingRepository, MessageSource messageSource, BabyBusinessRules babyBusinessRules) {
        this.sleepTrackingRules = sleepTrackingRules;
        this.sleepTrackingMapper = sleepTrackingMapper;
        this.sleepTrackingRepository = sleepTrackingRepository;
        this.messageSource = messageSource;
        this.babyBusinessRules = babyBusinessRules;
    }

    @Override
    public SleepTrackingResponse addSleepTrackingManuel(CreateSleepTrackingRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        sleepTrackingRules.checkIfEndDateAfterStartDate(
                request.startedAt() == null ? null : java.util.Date.from(request.startedAt()),
                request.endedAt() == null ? null : java.util.Date.from(request.endedAt())
        );

        sleepTrackingRules.checkSleepDurationNotTooLong(request.startedAt(), request.endedAt());
        sleepTrackingRules.ensureNoOverlappingSleep(request.babyId(), request.startedAt(), request.endedAt());

        SleepTracking entity = sleepTrackingMapper.sleepTrackingFromCreateRequest(request);
        entity.setBaby(baby);

        SleepTracking saved = sleepTrackingRepository.save(entity);
        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public SleepTrackingResponse startSleepTracking(StartSleepTrackingRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        sleepTrackingRules.ensureNoActiveSleepForBaby(request.babyId());

        SleepTracking entity = sleepTrackingMapper.sleepTrackingFromStartRequest(request);
        entity.setBaby(baby);

        SleepTracking saved = sleepTrackingRepository.save(entity);
        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public SleepTrackingResponse endSleepTracking(UpdateSleepTrackingRequest request) {
        SleepTracking entity = sleepTrackingRules.checkIfSleepTrackingExists(request.id());

        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());

        sleepTrackingRules.ensureSleepNotAlreadyEnded(entity);
        sleepTrackingRules.checkIfEndDateAfterStartDate(
                entity.getStartedAt(),
                request.endedAt() == null ? null : Date.from(request.endedAt())
        );
        sleepTrackingRules.checkSleepDurationNotTooLong(
                entity.getStartedAt() == null ? null : entity.getStartedAt().toInstant(),
                request.endedAt()
        );

        sleepTrackingMapper.updateSleepSessionFromRequest(request, entity);
        SleepTracking saved = sleepTrackingRepository.save(entity);
        return sleepTrackingMapper.toResponse(saved);
    }

    @Override
    public List<SleepTrackingListResponse> getSleepTrackingListByBabyId(Long babyId) {
        // Güvenlik: bebeğin giriş yapan kullanıcıya ait olduğu kontrol edilir (önceden sadece varlığı kontrol ediliyordu).
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        List<SleepTracking> sessions = sleepTrackingRepository.findByBabyId(babyId);
        List<SleepTrackingResponse> sessionResponses = sleepTrackingMapper.toResponseList(sessions);

        return List.of(new SleepTrackingListResponse(babyId, sessionResponses));
    }

    @Override
    public SleepTrackingResponse getActiveSleepTracking(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        // Uygulama kapatılıp açılınca ya da çıkış/giriş sonrası mobil sayacı buradan geri yükler
        return sleepTrackingRepository.findByBabyId(babyId).stream()
                .filter(s -> s.getEndedAt() == null
                        && s.getStartedAt() != null
                        && !sleepTrackingRules.isStaleOpenSession(s.getStartedAt().toInstant()))
                .max(Comparator.comparing(SleepTracking::getStartedAt))
                .map(sleepTrackingMapper::toResponse)
                .orElse(null);
    }

    @Override
    public List<SleepTrackingListResponse> getSleepTrackingListByBabyIdAndDate(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        ZonedDateTime startZdt = date.toInstant().atZone(AppTime.ZONE).toLocalDate().atStartOfDay(AppTime.ZONE);
        ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<SleepTracking> allSessions = sleepTrackingRepository.findByBabyId(babyId);

        List<SleepTrackingResponse> clippedResponses = sleepTrackingRules.clipSessionsToDay(allSessions, startOfDay, endOfDay);

        return List.of(new SleepTrackingListResponse(babyId, clippedResponses));
    }

    @Override
    public void deleteSleepTracking(Long id) {
        SleepTracking entity = sleepTrackingRules.checkIfSleepTrackingExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        sleepTrackingRepository.delete(entity);
    }



    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

}