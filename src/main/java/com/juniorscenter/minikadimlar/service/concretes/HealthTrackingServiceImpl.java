package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.HealthTracking;
import com.juniorscenter.minikadimlar.repository.HealthTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.HealthTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.healthTracking.CreateHealthTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking.HealthTrackingResponse;
import com.juniorscenter.minikadimlar.service.mappers.HealthTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.HealthCategoryRules;
import com.juniorscenter.minikadimlar.service.rules.HealthTrackingRules;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class HealthTrackingServiceImpl implements HealthTrackingService {
    private final BabyBusinessRules babyBusinessRules;
    private final HealthCategoryRules healthCategoryRules;
    private final HealthTrackingRepository healthTrackingRepository;
    private final HealthTrackingMapper healthTrackingMapper;
    private final HealthTrackingRules healthTrackingRules;

    public HealthTrackingServiceImpl(BabyBusinessRules babyBusinessRules,
                                     HealthCategoryRules healthCategoryRules,
                                     HealthTrackingRepository healthRecordRepository, HealthTrackingMapper healthTrackingMapper,
                                     HealthTrackingRules healthTrackingRules) {
        this.babyBusinessRules = babyBusinessRules;
        this.healthCategoryRules = healthCategoryRules;
        this.healthTrackingRepository = healthRecordRepository;
        this.healthTrackingMapper = healthTrackingMapper;
        this.healthTrackingRules = healthTrackingRules;
    }


    @Override
    public HealthTrackingResponse createHealthRecord(CreateHealthTrackingRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        var category = healthCategoryRules.getCategoryByNameOrThrow(request.category());

        HealthTracking entity = healthTrackingMapper.fromCreateRequest(request);
        entity.setBaby(baby);
        entity.setCategory(category);

        HealthTracking saved = healthTrackingRepository.save(entity);
        return healthTrackingMapper.toResponse(saved);
    }

    @Override
    public List<HealthTrackingResponse> getHealthRecordsByBabyId(Long babyId) {

        babyBusinessRules.checkOwnershipByBabyId(babyId);

        List<HealthTracking> records = healthTrackingRepository.findByBabyId(babyId);
        return healthTrackingMapper.toResponseList(sortNewestFirst(records));
    }

    @Override
    public List<HealthTrackingResponse> getHealthRecordsByBabyIdAndCategory(Long babyId, String categoryName) {

        babyBusinessRules.checkOwnershipByBabyId(babyId);
        var category = healthCategoryRules.getCategoryByNameOrThrow(categoryName);

        List<HealthTracking> records = healthTrackingRepository.findByBabyIdAndCategoryId(babyId, category.getId());
        return healthTrackingMapper.toResponseList(sortNewestFirst(records));
    }

    @Override
    public void deleteHealthRecord(Long id) {
        HealthTracking entity = healthTrackingRules.checkIfHealthTrackingExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        healthTrackingRepository.delete(entity);
    }

    // Kayıt tarihine göre yeniden eskiye: en yeni kayıt her zaman listenin en üstünde
    private List<HealthTracking> sortNewestFirst(List<HealthTracking> records) {
        return records.stream()
                .sorted(Comparator.comparing(HealthTracking::getRecordTime, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(HealthTracking::getId, Comparator.reverseOrder()))
                .toList();
    }
}