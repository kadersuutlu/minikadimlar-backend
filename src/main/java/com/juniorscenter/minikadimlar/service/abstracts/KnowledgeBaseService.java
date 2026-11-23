package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatbotSearchResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.UnansweredQueryResponse;

import java.util.List;

public interface KnowledgeBaseService {

    ChatbotSearchResponse search(String query, int limit);

    Long create(CreateKnowledgeRequest request);

    List<UnansweredQueryResponse> listUnanswered(int days);
}