package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.chatbot.ChatRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatResponse;
import com.juniorscenter.minikadimlar.service.rules.ChatBusinessRules;
import org.springframework.stereotype.Service;

public interface ChatService {
    ChatResponse askQuestion(ChatRequest request);
}
