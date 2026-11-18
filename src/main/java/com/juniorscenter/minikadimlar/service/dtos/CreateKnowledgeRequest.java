package com.juniorscenter.minikadimlar.service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateKnowledgeRequest(
        @NotBlank @Size(max = 500)
        String question,

        @NotBlank @Size(max = 5000)
        String answer,

        // Kullanıcının yazabileceği kelime çeşitleri, örn: "ağlıyor ağlama ağlar susmuyor"
        @Size(max = 1000)
        String keywords,

        @Size(max = 50)
        String ageRange,

        @Size(max = 255)
        String source,

        boolean urgent,

        boolean approved
) {}