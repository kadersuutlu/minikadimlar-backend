package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.ChatbotFeedbackRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.FeedbackSummaryResponse;

import java.util.List;

public interface ChatbotFeedbackService {

    // Makale bulunamazsa false döner
    boolean save(ChatbotFeedbackRequest request);

    List<FeedbackSummaryResponse> summary();
}