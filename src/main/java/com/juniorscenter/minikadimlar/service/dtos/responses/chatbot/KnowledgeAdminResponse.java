package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

import java.time.LocalDateTime;

public record KnowledgeAdminResponse(
        Long id,
        String question,
        String answer,
        String keywords,
        String source,
        boolean urgent,
        boolean approved,
        LocalDateTime approvedAt,
        String approvedBy,
        LocalDateTime updatedAt,
        Long contentId
) {}