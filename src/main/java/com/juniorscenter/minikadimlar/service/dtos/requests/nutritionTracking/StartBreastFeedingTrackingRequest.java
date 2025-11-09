package com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking;

import com.juniorscenter.minikadimlar.entity.enums.BreastSide;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record StartBreastFeedingTrackingRequest(
        @NotNull Long babyId,
        @NotNull Instant startedAt,
        @NotNull BreastSide side
) {}
