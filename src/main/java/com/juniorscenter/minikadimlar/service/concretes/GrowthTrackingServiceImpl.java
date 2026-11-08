package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.HeightRecord;
import com.juniorscenter.minikadimlar.entity.WeightRecord;
import com.juniorscenter.minikadimlar.entity.HeadCircumferenceRecord;
import com.juniorscenter.minikadimlar.repository.HeightRecordRepository;
import com.juniorscenter.minikadimlar.repository.WeightRecordRepository;
import com.juniorscenter.minikadimlar.repository.HeadCircumferenceRecordRepository;
import com.juniorscenter.minikadimlar.service.abstracts.GrowthTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeadCircumferenceRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateWeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateHeadCircumferenceRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateHeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateWeightRequest;
import com.juniorscenter.minikadimlar.entity.Baby;
import java.time.Instant;
import java.util.Comparator;
import java.util.Date;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.*;
import com.juniorscenter.minikadimlar.service.mappers.HeightRecordMapper;
import com.juniorscenter.minikadimlar.service.mappers.WeightRecordMapper;
import com.juniorscenter.minikadimlar.service.mappers.HeadCircumferenceRecordMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.GrowthTrackingRules;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GrowthTrackingServiceImpl implements GrowthTrackingService {
    private final BabyBusinessRules babyBusinessRules;
    private final HeightRecordMapper heightRecordMapper;
    private final WeightRecordMapper weightRecordMapper;
    private final HeadCircumferenceRecordMapper headCircumferenceRecordMapper;
    private final HeightRecordRepository heightRecordRepository;
    private final WeightRecordRepository weightRecordRepository;
    private final HeadCircumferenceRecordRepository headCircumferenceRecordRepository;
    private final GrowthTrackingRules growthTrackingRules;


    public GrowthTrackingServiceImpl(BabyBusinessRules babyBusinessRules,
                                     HeightRecordMapper heightRecordMapper,
                                     WeightRecordMapper weightRecordMapper,
                                     HeadCircumferenceRecordMapper headCircumferenceRecordMapper,
                                     HeightRecordRepository heightRecordRepository,
                                     WeightRecordRepository weightRecordRepository,
                                     HeadCircumferenceRecordRepository headCircumferenceRecordRepository,
                                     GrowthTrackingRules growthTrackingRules) {
        this.babyBusinessRules = babyBusinessRules;
        this.heightRecordMapper = heightRecordMapper;
        this.weightRecordMapper = weightRecordMapper;
        this.headCircumferenceRecordMapper = headCircumferenceRecordMapper;
        this.heightRecordRepository = heightRecordRepository;
        this.weightRecordRepository = weightRecordRepository;
        this.headCircumferenceRecordRepository = headCircumferenceRecordRepository;
        this.growthTrackingRules = growthTrackingRules;
    }


    @Override
    public HeightResponse createHeight(CreateHeightRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        checkDate(baby, request.heightDate());

        HeightRecord entity = heightRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        HeightRecord saved = heightRecordRepository.save(entity);
        return heightRecordMapper.toResponse(saved);
    }

    @Override
    public WeightResponse createWeight(CreateWeightRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        checkDate(baby, request.weightDate());

        WeightRecord entity = weightRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        WeightRecord saved = weightRecordRepository.save(entity);
        return weightRecordMapper.toResponse(saved);
    }

    @Override
    public HeadCircumferenceResponse createHeadCircumference(CreateHeadCircumferenceRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());
        checkDate(baby, request.headCircumferenceDate());

        HeadCircumferenceRecord entity = headCircumferenceRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        HeadCircumferenceRecord saved = headCircumferenceRecordRepository.save(entity);
        return headCircumferenceRecordMapper.toResponse(saved);
    }

    @Override
    public List<HeightListResponse> getHeightTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasHeightRecords(babyId);
        // Ölçüm tarihine göre eskiden yeniye sıralı: listenin son elemanı her zaman tarihi en geç olan ölçümdür
        List<HeightRecord> records = heightRecordRepository.findByBabyId(babyId).stream()
                .sorted(Comparator.comparing(HeightRecord::getHeightDate).thenComparing(HeightRecord::getId))
                .toList();
        HeightListResponse response = heightRecordMapper.toListResponse(babyId, records);
        return List.of(response);
    }

    @Override
    public List<WeightListResponse> getWeightTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasWeightRecords(babyId);
        List<WeightRecord> records = weightRecordRepository.findByBabyId(babyId).stream()
                .sorted(Comparator.comparing(WeightRecord::getWeightDate).thenComparing(WeightRecord::getId))
                .toList();
        WeightListResponse response = weightRecordMapper.toListResponse(babyId, records);
        return List.of(response);
    }

    @Override
    public List<HeadCircumferenceListResponse> getHeadCircumferenceTrackingListByBabyId(Long babyId) {

        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasHeadCircumferenceRecords(babyId);
        List<HeadCircumferenceRecord> records = headCircumferenceRecordRepository.findByBabyId(babyId).stream()
                .sorted(Comparator.comparing(HeadCircumferenceRecord::getHeadCircumferenceDate).thenComparing(HeadCircumferenceRecord::getId))
                .toList();
        HeadCircumferenceListResponse response = headCircumferenceRecordMapper.toListResponse(babyId, records);
        return List.of(response);
    }

    @Override
    public HeightResponse updateHeight(Long id, UpdateHeightRequest request) {
        HeightRecord entity = growthTrackingRules.checkIfHeightRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        checkDate(entity.getBaby(), request.heightDate());

        entity.setHeight(request.height());
        entity.setHeightDate(Date.from(request.heightDate()));
        return heightRecordMapper.toResponse(heightRecordRepository.save(entity));
    }

    @Override
    public WeightResponse updateWeight(Long id, UpdateWeightRequest request) {
        WeightRecord entity = growthTrackingRules.checkIfWeightRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        checkDate(entity.getBaby(), request.weightDate());

        entity.setWeight(request.weight());
        entity.setWeightDate(Date.from(request.weightDate()));
        return weightRecordMapper.toResponse(weightRecordRepository.save(entity));
    }

    @Override
    public HeadCircumferenceResponse updateHeadCircumference(Long id, UpdateHeadCircumferenceRequest request) {
        HeadCircumferenceRecord entity = growthTrackingRules.checkIfHeadCircumferenceRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        checkDate(entity.getBaby(), request.headCircumferenceDate());

        entity.setHeadCircumference(request.headCircumference());
        entity.setHeadCircumferenceDate(Date.from(request.headCircumferenceDate()));
        return headCircumferenceRecordMapper.toResponse(headCircumferenceRecordRepository.save(entity));
    }

    /** Ölçüm tarihi gelecekte veya bebeğin doğumundan önce olamaz. */
    private void checkDate(Baby baby, Instant date) {
        growthTrackingRules.checkIfDateIsNotInFuture(date);
        babyBusinessRules.checkDateNotBeforeBirth(baby, date);
    }

    @Override
    public void deleteHeightRecord(Long id) {
        HeightRecord entity = growthTrackingRules.checkIfHeightRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        heightRecordRepository.delete(entity);
    }

    @Override
    public void deleteWeightRecord(Long id) {
        WeightRecord entity = growthTrackingRules.checkIfWeightRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        weightRecordRepository.delete(entity);
    }

    @Override
    public void deleteHeadCircumferenceRecord(Long id) {
        HeadCircumferenceRecord entity = growthTrackingRules.checkIfHeadCircumferenceRecordExists(id);
        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());
        headCircumferenceRecordRepository.delete(entity);
    }
}