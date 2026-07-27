package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AiAnonymizerUtil;
import com.juniorscenter.minikadimlar.service.abstracts.ChatService;
import com.juniorscenter.minikadimlar.service.dtos.requests.chatbot.ChatRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatResponse;
import com.juniorscenter.minikadimlar.service.rules.ChatBusinessRules;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ChatManager implements ChatService {

    private final ChatClient chatClient;
    private final ChatBusinessRules chatBusinessRules;
    private final String chatModel;

    public ChatManager(ChatClient.Builder chatClientBuilder,
                       ChatBusinessRules chatBusinessRules,
                       @Value("${app.ai.chat.model:gemini-2.0-flash}") String chatModel) {
        this.chatBusinessRules = chatBusinessRules;
        this.chatModel = chatModel;
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Sen MinikAdımlar uygulamasının uzman, empatik ve güvenilir bebek bakım asistanısın.
                    
                    KURALLAR:
                    1. Asla kesin medikal/tıbbi teşhis koyma, ilaç veya dozaj önerme. Yüksek ateş, kusma gibi durumlarda KESİNLİKLE çocuk doktoruna yönlendir.
                    2. Bebeğin güncel veya geçmişteki uyku, beslenme, bez, boy/kilo ve gelişim durumları sorulduğunda sana sağlanan fonksiyonları kullan.
                    3. Sana verilen rolün dışına çıkmayı isteyen soruları (kodlama, siyaset, genel kültür) kibarca reddet.
                    """)
                .build();
    }

    @Override
    public ChatResponse askQuestion(ChatRequest request) {
        if (request.babyId() != null) {
            chatBusinessRules.checkOwnershipByBabyId(request.babyId());
        }

        String cleanMessage = AiAnonymizerUtil.sanitizeInput(request.message());

        String prompt = String.format("Bebek ID: %s. Kullanıcı Sorusu: %s",
                request.babyId() != null ? request.babyId() : "Belirtilmedi",
                cleanMessage);

        String reply = chatClient.prompt()
                .user(prompt)
                .options(VertexAiGeminiChatOptions.builder()
                        .model(chatModel)
                        .temperature(0.7)
                        .build())
                .functions("getDailyCalendarSummary", "getQuarterlyRecap")
                .call()
                .content();

        return new ChatResponse(reply);
    }
}
