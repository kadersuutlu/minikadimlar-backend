package com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking;

import com.juniorscenter.minikadimlar.entity.enums.BreastSide;

import java.time.Instant;

public record NutritionTrackingResponse(
        Long id,
        String type,
        Instant startedAt,
        Instant endedAt,
        Long durationMinutes,
        Integer amountMl,
        BreastSide breastSide
) {}
