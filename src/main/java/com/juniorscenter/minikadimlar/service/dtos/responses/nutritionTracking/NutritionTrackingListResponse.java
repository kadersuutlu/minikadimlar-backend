package com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking;

import java.util.List;

public record NutritionTrackingListResponse(
        Long babyId,
        List<NutritionTrackingResponse> sessions,
        Long totalBreastMinutes
) {}
