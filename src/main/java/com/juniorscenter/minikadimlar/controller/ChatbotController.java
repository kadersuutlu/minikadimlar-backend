package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeBaseService;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeSearchResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatbotSearchResponse;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final KnowledgeBaseService knowledgeBaseService;

    public ChatbotController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /**
     * Soruya en uygun onaylı içerikleri döner. Sonuç yoksa boş liste döner;
     * mobil bu durumda "Bu konuda içeriğimiz yok, lütfen doktorunuza danışın" gösterebilir.
     */
    @GetMapping("/search")
    public ChatbotSearchResponse search(@RequestParam String q,
                                        @RequestParam(defaultValue = "3") int limit) {
        return knowledgeBaseService.search(q, limit);
    }

    /** Bilgi tabanına soru-cevap ekler. Sadece ADMIN. */
    @PostMapping("/knowledge")
    public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody CreateKnowledgeRequest request) {
        Long id = knowledgeBaseService.create(request);
        return new ResponseEntity<>(Map.of("id", id), HttpStatus.CREATED);
    }
}
