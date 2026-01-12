package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBottleFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBreastFeedingTrackingManuelRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.EndBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.StartBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public interface NutritionTrackingService {
    NutritionTrackingResponse addBreastFeedingTrackingManuel(CreateBreastFeedingTrackingManuelRequest request);
    NutritionTrackingResponse startBreastFeedingTracking(StartBreastFeedingTrackingRequest request);
    NutritionTrackingResponse endBreastFeedingTracking(EndBreastFeedingTrackingRequest request);

    NutritionTrackingResponse addBottleFeedingTracking(CreateBottleFeedingTrackingRequest request);

    List<NutritionTrackingListResponse> getNutritionTrackingListByBabyId(Long babyId);
    List<NutritionTrackingListResponse> getNutritionTrackingListByBabyIdAndDate(Long babyId, Date date);

    void deleteNutritionTracking(Long id);
}
