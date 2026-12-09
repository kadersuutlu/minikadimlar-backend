package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

import java.util.List;

public record ChatbotSearchResponse(
        // OK | EMERGENCY | OUT_OF_SCOPE | NO_RESULT  -> mobil ekranı buna göre gösterir
        String status,
        // EMERGENCY, OUT_OF_SCOPE ve NO_RESULT durumunda kullanıcıya gösterilecek standart mesaj
        String message,
        List<KnowledgeSearchResponse> results
) {}