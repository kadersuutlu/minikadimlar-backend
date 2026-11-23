package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

import java.time.LocalDateTime;

public record UnansweredQueryResponse(
        String query,
        long count,
        LocalDateTime lastAskedAt
) {}