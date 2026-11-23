package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeBaseService;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatbotSearchResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.UnansweredQueryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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

    public ChatbotController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    // Kullanıcı sorusuna en uygun onaylı içerikler + acil durum uyarısı
    @GetMapping("/search")
    public ChatbotSearchResponse search(@RequestParam String q,
                                        @RequestParam(defaultValue = "3") int limit) {
        return knowledgeBaseService.search(q, limit);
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
}