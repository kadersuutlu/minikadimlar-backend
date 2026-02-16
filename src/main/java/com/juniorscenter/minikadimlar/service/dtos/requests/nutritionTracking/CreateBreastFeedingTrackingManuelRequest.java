package com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking;

import com.juniorscenter.minikadimlar.entity.enums.BreastSide;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateBreastFeedingTrackingManuelRequest(
        @NotNull Long babyId,
        @NotNull Date startedAt,
        @NotNull Date endedAt,
        @NotNull BreastSide side
) {}
