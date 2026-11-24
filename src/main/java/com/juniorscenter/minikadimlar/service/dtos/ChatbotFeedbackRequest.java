package com.juniorscenter.minikadimlar.service.dtos;

import jakarta.validation.constraints.NotNull;

public record ChatbotFeedbackRequest(
        @NotNull
        Long knowledgeId,

        @NotNull
        Boolean helpful
) {}