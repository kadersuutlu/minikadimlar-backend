package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.*;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface GrowthTrackingService {
    HeightResponse createHeight(CreateHeightRequest request);
    WeightResponse createWeight(CreateWeightRequest request);
    HeadCircumferenceResponse createHeadCircumference(CreateHeadCircumferenceRequest request);

    List<HeightListResponse> getHeightTrackingListByBabyId(Long babyId);
    List<WeightListResponse> getWeightTrackingListByBabyId(Long babyId);
    List<HeadCircumferenceListResponse> getHeadCircumferenceTrackingListByBabyId(Long babyId);

    HeightResponse updateHeight(Long id, UpdateHeightRequest request);
    WeightResponse updateWeight(Long id, UpdateWeightRequest request);
    HeadCircumferenceResponse updateHeadCircumference(Long id, UpdateHeadCircumferenceRequest request);

    void deleteHeightRecord(Long id);
    void deleteWeightRecord(Long id);
    void deleteHeadCircumferenceRecord(Long id);
}
