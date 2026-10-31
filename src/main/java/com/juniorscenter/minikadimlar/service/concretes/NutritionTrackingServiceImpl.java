package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.entity.BottleFeedingTracking;
import com.juniorscenter.minikadimlar.entity.BreastFeedingTracking;
import com.juniorscenter.minikadimlar.entity.NutritionTracking;
import com.juniorscenter.minikadimlar.repository.NutritionTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.NutritionTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBottleFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBreastFeedingTrackingManuelRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.EndBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.StartBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import com.juniorscenter.minikadimlar.service.mappers.NutritionTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.NutritionTrackingRules;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@Service
public class NutritionTrackingServiceImpl implements NutritionTrackingService {
    private final NutritionTrackingMapper nutritionTrackingMapper;
    private final NutritionTrackingRules nutritionTrackingRules;
    private final NutritionTrackingRepository nutritionTrackingRepository;
    private final BabyBusinessRules babyBusinessRules;

    public NutritionTrackingServiceImpl(
            NutritionTrackingMapper nutritionTrackingMapper,
            NutritionTrackingRules nutritionTrackingRules,
            NutritionTrackingRepository nutritionTrackingRepository,
            BabyBusinessRules babyBusinessRules
    ) {
        this.nutritionTrackingMapper = nutritionTrackingMapper;
        this.nutritionTrackingRules = nutritionTrackingRules;
        this.nutritionTrackingRepository = nutritionTrackingRepository;
        this.babyBusinessRules = babyBusinessRules;
    }

    @Override
    public NutritionTrackingResponse addBreastFeedingTrackingManuel(CreateBreastFeedingTrackingManuelRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        nutritionTrackingRules.checkIfEndDateAfterStartDate(request.startedAt(), request.endedAt());
        nutritionTrackingRules.ensureNoOverlappingNutrition(
                request.babyId(),
                request.startedAt(),
                request.endedAt()
        );

        BreastFeedingTracking entity = nutritionTrackingMapper.breastFromManual(request);
        entity.setBaby(baby);

        BreastFeedingTracking saved = nutritionTrackingRepository.save(entity);
        return nutritionTrackingMapper.toResponse(saved);
    }

    @Override
    public NutritionTrackingResponse startBreastFeedingTracking(StartBreastFeedingTrackingRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        nutritionTrackingRules.ensureNoActiveBreastForBaby(request.babyId());
        nutritionTrackingRules.ensureNoOverlappingNutrition(
                request.babyId(),
                request.startedAt(),
                null
        );

        BreastFeedingTracking entity = nutritionTrackingMapper.breastFromStart(request);
        entity.setBaby(baby);

        BreastFeedingTracking saved = nutritionTrackingRepository.save(entity);
        return nutritionTrackingMapper.toResponse(saved);
    }

    @Override
    public NutritionTrackingResponse endBreastFeedingTracking(EndBreastFeedingTrackingRequest request) {
        BreastFeedingTracking entity = (BreastFeedingTracking) nutritionTrackingRules.checkIfNutritionTrackingExists(request.id());

        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());

        nutritionTrackingRules.ensureBreastNotAlreadyEnded(entity);
        nutritionTrackingRules.checkIfEndDateAfterStartDate(entity.getStartedAt(), Date.from(request.endedAt()));

        entity.setEndedAt(Date.from(request.endedAt()));
        BreastFeedingTracking saved = nutritionTrackingRepository.save(entity);
        return nutritionTrackingMapper.toResponse(saved);
    }

    @Override
    public NutritionTrackingResponse addBottleFeedingTracking(CreateBottleFeedingTrackingRequest request) {
        babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        nutritionTrackingRules.ensureNoOverlappingNutrition(
                request.babyId(),
                request.startedAt(),
                null
        );
        BottleFeedingTracking entity = nutritionTrackingMapper.bottleFromCreate(request);
        BottleFeedingTracking saved = nutritionTrackingRepository.save(entity);
        return nutritionTrackingMapper.toResponse(saved);
    }

    @Override
    public List<NutritionTrackingListResponse> getNutritionTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);
        List<NutritionTracking> sessions = nutritionTrackingRepository.findByBabyIdOrderByStartedAtAsc(babyId);
        List<NutritionTrackingResponse> responses = nutritionTrackingMapper.toResponseList(sessions);
        Long totalBreastMinutes = nutritionTrackingRules.computeTotalBreastMinutes(responses);
        return List.of(new NutritionTrackingListResponse(babyId, responses, totalBreastMinutes));
    }

    @Override
    public List<NutritionTrackingListResponse> getNutritionTrackingListByBabyIdAndDate(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        ZonedDateTime startZdt = date.toInstant().atZone(AppTime.ZONE).toLocalDate().atStartOfDay(AppTime.ZONE);
        ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<NutritionTracking> allSessions = nutritionTrackingRepository.findByBabyIdOrderByStartedAtAsc(babyId);
        List<NutritionTrackingResponse> responses = nutritionTrackingRules.clipSessionsToDay(allSessions, startOfDay, endOfDay);
        Long totalBreastMinutes = nutritionTrackingRules.computeTotalBreastMinutes(responses);
        return List.of(new NutritionTrackingListResponse(babyId, responses, totalBreastMinutes));

    }

    @Override
    public void deleteNutritionTracking(Long id) {
        NutritionTracking entity = nutritionTrackingRules.checkIfNutritionTrackingExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        nutritionTrackingRepository.delete(entity);
    }
}
