package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

import java.util.List;

public record ChatbotSearchResponse(
        // Soruda acil durum belirtisi varsa true. Mobil bu durumda uyarıyı en üstte, kırmızı gösterir.
        boolean emergency,
        String emergencyMessage,
        List<KnowledgeSearchResponse> results
) {}