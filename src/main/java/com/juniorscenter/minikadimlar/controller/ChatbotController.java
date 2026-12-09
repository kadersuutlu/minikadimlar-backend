package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.ChatbotFeedbackService;
import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeAdminService;
import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeBaseService;
import com.juniorscenter.minikadimlar.service.dtos.ChatbotFeedbackRequest;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.KnowledgeApprovalRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatbotSearchResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.FeedbackSummaryResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeAdminResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.UnansweredQueryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final KnowledgeBaseService knowledgeBaseService;
    private final ChatbotFeedbackService feedbackService;
    private final KnowledgeAdminService knowledgeAdminService;

    public ChatbotController(KnowledgeBaseService knowledgeBaseService,
                             ChatbotFeedbackService feedbackService,
                             KnowledgeAdminService knowledgeAdminService) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.feedbackService = feedbackService;
        this.knowledgeAdminService = knowledgeAdminService;
    }

    // Kullanıcı sorusuna en uygun onaylı içerikler + durum (OK, EMERGENCY, OUT_OF_SCOPE, NO_RESULT)
    @GetMapping("/search")
    public ChatbotSearchResponse search(@RequestParam String q,
                                        @RequestParam(defaultValue = "3") int limit) {
        return knowledgeBaseService.search(q, limit);
    }

    // Kullanıcı: "Bu cevap faydalı mı?" geri bildirimi. Makale yoksa 404
    @PostMapping("/feedback")
    public ResponseEntity<Void> feedback(@Valid @RequestBody ChatbotFeedbackRequest request) {
        return feedbackService.save(request)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // Admin: bilgi tabanına yeni soru-cevap ekler
    @PostMapping("/knowledge")
    public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody CreateKnowledgeRequest request) {
        Long id = knowledgeBaseService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    // Admin: son X günde cevabı bulunamayan sorular, en çok sorulandan aza
    @GetMapping("/unanswered")
    public List<UnansweredQueryResponse> unanswered(@RequestParam(defaultValue = "30") int days) {
        return knowledgeBaseService.listUnanswered(days);
    }

    // Admin: makale bazında faydalı / faydalı değil sayıları
    @GetMapping("/feedback/summary")
    public List<FeedbackSummaryResponse> feedbackSummary() {
        return feedbackService.summary();
    }

    // Admin: içerik listesi (approved=false ile sadece onay bekleyenler)
    @GetMapping("/admin/knowledge")
    public List<KnowledgeAdminResponse> listKnowledge(@RequestParam(required = false) Boolean approved) {
        return knowledgeAdminService.list(approved);
    }

    // Admin: içeriği onayla / kapat. Onaylayan admin ve tarih kaydedilir
    @PatchMapping("/admin/knowledge/{id}/approval")
    public ResponseEntity<Void> setApproval(@PathVariable Long id,
                                            @Valid @RequestBody KnowledgeApprovalRequest request,
                                            Authentication authentication) {
        return knowledgeAdminService.setApproval(id, request.approved(), authentication.getName())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // Admin: içeriği düzenle. Düzenlenen içerik onaysız olur, tekrar onaylanmalı
    @PutMapping("/admin/knowledge/{id}")
    public ResponseEntity<Void> updateKnowledge(@PathVariable Long id,
                                                @Valid @RequestBody CreateKnowledgeRequest request) {
        return knowledgeAdminService.update(id, request)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // Admin: içeriği sil
    @DeleteMapping("/admin/knowledge/{id}")
    public ResponseEntity<Void> deleteKnowledge(@PathVariable Long id) {
        return knowledgeAdminService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}