package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeSearchResponse;

import java.util.List;

public interface KnowledgeBaseService {

    // Soruya en uygun onaylı soru-cevapları döner (yapay zeka kullanmaz)
    List<KnowledgeSearchResponse> search(String query, int limit);

    // Bilgi tabanına yeni soru-cevap ekler (sadece ADMIN)
    Long create(CreateKnowledgeRequest request);
}
