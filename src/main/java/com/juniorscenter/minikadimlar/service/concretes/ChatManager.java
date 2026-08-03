package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AiAnonymizerUtil;
import com.juniorscenter.minikadimlar.service.abstracts.ChatService;
import com.juniorscenter.minikadimlar.service.dtos.requests.chatbot.ChatRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.calendar.CalendarToolRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import com.juniorscenter.minikadimlar.service.rules.ChatBusinessRules;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Stream;


@Service
public class ChatManager implements ChatService {

    private final ChatClient chatClient;
    private final ChatBusinessRules chatBusinessRules;

    private final ToolCallback[] toolCallbacks;


    public ChatManager(
            ChatClient.Builder chatClientBuilder,
            ChatBusinessRules chatBusinessRules,
            Function<CalendarToolRequest, CalendarDayResponse> getDailyCalendarSummary,
            Function<QuarterlyRecapRequest, QuarterlyRecapResponse> getQuarterlyRecap
    ) {

        this.chatBusinessRules = chatBusinessRules;


        this.toolCallbacks = Stream.concat(
                Arrays.stream(ToolCallbacks.from(getDailyCalendarSummary)),
                Arrays.stream(ToolCallbacks.from(getQuarterlyRecap))
        ).toArray(ToolCallback[]::new);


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
                .toolCallbacks(toolCallbacks)
                .call()
                .content();


        return new ChatResponse(reply);
    }
}