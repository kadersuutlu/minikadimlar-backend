package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeAdminResponse;

import java.util.List;

public interface KnowledgeAdminService {

    // approved null ise hepsi, true/false ise filtrelenmiş liste
    List<KnowledgeAdminResponse> list(Boolean approved);

    // İçerik yoksa false döner
    boolean setApproval(Long id, boolean approved, String adminEmail);

    // Düzenlenen içerik onaysız olur. İçerik yoksa false döner
    boolean update(Long id, CreateKnowledgeRequest request);

    boolean delete(Long id);
}