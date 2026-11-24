package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

public record FeedbackSummaryResponse(
        Long knowledgeId,
        String question,
        long helpfulCount,
        long notHelpfulCount
) {}