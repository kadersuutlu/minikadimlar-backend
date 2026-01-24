package com.juniorscenter.minikadimlar.service.dtos.requests.content;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateContentRequest(
        @NotNull ContentAudience contentAudience,
        @NotBlank String title,
        @NotBlank String summary,
        @NotBlank String text
) {
}
