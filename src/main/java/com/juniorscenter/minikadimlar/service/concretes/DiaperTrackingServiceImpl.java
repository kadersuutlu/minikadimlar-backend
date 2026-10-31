package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.DiaperTracking;
import com.juniorscenter.minikadimlar.repository.DiaperTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.DiaperTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.diaperTracking.CreateDiaperTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingResponse;
import com.juniorscenter.minikadimlar.service.mappers.DiaperTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.DiaperTrackingRules;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DiaperTrackingServiceImpl implements DiaperTrackingService {
    private final DiaperTrackingRepository diaperTrackingRepository;
    private final DiaperTrackingMapper diaperTrackingMapper;
    private final DiaperTrackingRules diaperTrackingRules;
    private final BabyBusinessRules babyBusinessRules;
    private final MessageSource messageSource;

    public DiaperTrackingServiceImpl(DiaperTrackingRepository diaperTrackingRepository, DiaperTrackingMapper diaperTrackingMapper, DiaperTrackingRules diaperTrackingRules, MessageSource messageSource, BabyBusinessRules babyBusinessRules) {
        this.diaperTrackingRepository = diaperTrackingRepository;
        this.diaperTrackingMapper = diaperTrackingMapper;
        this.diaperTrackingRules = diaperTrackingRules;
        this.messageSource = messageSource;
        this.babyBusinessRules = babyBusinessRules;
    }


    @Override
    public DiaperTrackingResponse createDiaperTracking(CreateDiaperTrackingRequest request) {
        Baby baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        diaperTrackingRules.checkIfDateIsNotInFuture(request.date());
        // Geçmişe dönük ekleme serbest, ancak doğumdan önceki bir tarihe kayıt eklenemez
        babyBusinessRules.checkDateNotBeforeBirth(baby, request.date());

        DiaperTracking entity = diaperTrackingMapper.diaperTrackingFromCreateRequest(request);

        entity.setBaby(baby);
        DiaperTracking saved = diaperTrackingRepository.save(entity);

        return diaperTrackingMapper.toResponse(saved);
    }

    @Override
    public List<DiaperTrackingListResponse> getDiaperTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        List<DiaperTracking> sessions = diaperTrackingRepository.findByBabyId(babyId);
        List<DiaperTrackingResponse> sessionResponses = diaperTrackingMapper.toListResponse(sessions);

        return List.of(new DiaperTrackingListResponse(babyId, sessionResponses));
    }

    @Override
    public List<DiaperTrackingListResponse> getDiaperTrackingListByBabyIdAndDate(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        java.time.ZonedDateTime startZdt = date.toInstant().atZone(AppTime.ZONE).toLocalDate().atStartOfDay(AppTime.ZONE);
        java.time.ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<DiaperTracking> sessions = diaperTrackingRepository.findByBabyIdAndDateBetween(babyId, startOfDay, endOfDay);
        List<DiaperTrackingResponse> sessionsResponse = diaperTrackingMapper.toListResponse(sessions);

        return List.of(new DiaperTrackingListResponse(babyId, sessionsResponse));
    }

    @Override
    public void deleteDiaperTracking(Long id) {
        DiaperTracking entity = diaperTrackingRules.checkIfDiaperTrackingExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        diaperTrackingRepository.delete(entity);
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

}
