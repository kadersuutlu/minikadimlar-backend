package com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateFirstMomentRequest(
        @NotNull Long babyId,
        @NotBlank String title,
        @NotBlank String notes,
        @NotNull Date date,
        @Schema(hidden = true) String photo
) {
}
