package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.ChatService;
import com.juniorscenter.minikadimlar.service.dtos.requests.chatbot.ChatRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> ask(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = chatService.askQuestion(request);
        return ResponseEntity.ok(response);
    }
}