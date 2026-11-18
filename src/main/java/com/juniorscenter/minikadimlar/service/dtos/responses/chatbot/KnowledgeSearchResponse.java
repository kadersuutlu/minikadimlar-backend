package com.juniorscenter.minikadimlar.service.dtos.responses.chatbot;

/**
 * Bilgi tabanında bulunan bir soru-cevap.
 * urgent = true ise mobil, cevabın yanında "doktora / 112'ye başvurun" uyarısı göstermeli.
 */
public record KnowledgeSearchResponse(
        Long id,
        String question,
        String answer,
        String ageRange,
        String source,
        boolean urgent,
        double score
) {}
