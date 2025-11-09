package com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateBottleFeedingTrackingRequest(
        @NotNull Long babyId,
        @NotNull Date startedAt,
        @NotNull @Min(1) Integer amountMl
) {}
