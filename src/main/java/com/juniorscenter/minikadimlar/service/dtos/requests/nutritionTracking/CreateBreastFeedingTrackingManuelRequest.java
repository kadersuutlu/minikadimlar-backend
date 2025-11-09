package com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking;

import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateBreastFeedingTrackingManuelRequest(
        @NotNull Long babyId,
        @NotNull Date startedAt,
        @NotNull Date endedAt
) {}
