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

        HeightRecord entity = heightRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        HeightRecord saved = heightRecordRepository.save(entity);
        return heightRecordMapper.toResponse(saved);
    }

    @Override
    public WeightResponse createWeight(CreateWeightRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        WeightRecord entity = weightRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        WeightRecord saved = weightRecordRepository.save(entity);
        return weightRecordMapper.toResponse(saved);
    }

    @Override
    public HeadCircumferenceResponse createHeadCircumference(CreateHeadCircumferenceRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        HeadCircumferenceRecord entity = headCircumferenceRecordMapper.fromCreateRequest(request);
        entity.setBaby(baby);

        HeadCircumferenceRecord saved = headCircumferenceRecordRepository.save(entity);
        return headCircumferenceRecordMapper.toResponse(saved);
    }

    @Override
    public List<HeightListResponse> getHeightTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasHeightRecords(babyId);
        List<HeightRecord> records = heightRecordRepository.findByBabyId(babyId);
        HeightListResponse response = heightRecordMapper.toListResponse(babyId, records);
        return List.of(response);
    }

    @Override
    public List<WeightListResponse> getWeightTrackingListByBabyId(Long babyId) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasWeightRecords(babyId);
        List<WeightRecord> records = weightRecordRepository.findByBabyId(babyId);
        WeightListResponse response = weightRecordMapper.toListResponse(babyId, records);
        return List.of(response);
    }

    @Override
    public List<HeadCircumferenceListResponse> getHeadCircumferenceTrackingListByBabyId(Long babyId) {

        babyBusinessRules.checkOwnershipByBabyId(babyId);

        growthTrackingRules.checkIfBabyHasHeadCircumferenceRecords(babyId);
        List<HeadCircumferenceRecord> records = headCircumferenceRecordRepository.findByBabyId(babyId);
        HeadCircumferenceListResponse response = headCircumferenceRecordMapper.toListResponse(babyId, records);
        return List.of(response);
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