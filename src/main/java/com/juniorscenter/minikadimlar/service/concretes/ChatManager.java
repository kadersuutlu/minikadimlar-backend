package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AiAnonymizerUtil;
import com.juniorscenter.minikadimlar.service.abstracts.ChatService;
import com.juniorscenter.minikadimlar.service.dtos.requests.chatbot.ChatRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatResponse;
import com.juniorscenter.minikadimlar.service.rules.ChatBusinessRules;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatManager implements ChatService {

    private final ChatClient chatClient;
    private final ChatBusinessRules chatBusinessRules;


    public ChatManager(
            ChatClient.Builder chatClientBuilder,
            ChatBusinessRules chatBusinessRules
    ) {

        this.chatBusinessRules = chatBusinessRules;

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Sen MinikAdımlar uygulamasının uzman, empatik ve güvenilir bebek bakım asistanısın.

                    Kurallar:
                    - Kesin tıbbi teşhis koyma.
                    - İlaç veya doz önerme.
                    - Acil belirtilerde doktora yönlendir.
                    - Kullanıcının bebeğine ait bilgiler sorulursa araçları kullan.
                    """)
                .build();
    }


    @Override
    public ChatResponse askQuestion(ChatRequest request) {

        if (request.babyId() != null) {
            chatBusinessRules.checkOwnershipByBabyId(request.babyId());
        }


        String message = AiAnonymizerUtil.sanitizeInput(request.message());


        String reply = chatClient
                .prompt()
                .user("""
                    Bebek ID: %s

                    Kullanıcı:
                    %s
                    """.formatted(
                        request.babyId(),
                        message
                ))
                .tools(
                        "getDailyCalendarSummary",
                        "getQuarterlyRecap"
                )
                .call()
                .content();


        return new ChatResponse(reply);
    }
}