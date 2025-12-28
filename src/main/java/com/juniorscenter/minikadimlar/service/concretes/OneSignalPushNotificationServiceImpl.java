package com.juniorscenter.minikadimlar.service.concretes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.juniorscenter.minikadimlar.service.abstracts.PushNotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OneSignalPushNotificationServiceImpl implements PushNotificationService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private final String appId;
    private final String restApiKey;

    public OneSignalPushNotificationServiceImpl(
            ObjectMapper objectMapper,
            @Value("${onesignal.app-id:}") String appId,
            @Value("${onesignal.rest-api-key:}") String restApiKey
    ) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
        this.appId = appId;
        this.restApiKey = restApiKey;
    }

    @Override
    public void sendToPlayerIds(List<String> playerIds, String title, String body, String data) {
        if (playerIds == null || playerIds.isEmpty()) {
            return;
        }
        if (appId == null || appId.isBlank() || restApiKey == null || restApiKey.isBlank()) {
            throw new IllegalStateException("OneSignal credentials are missing. Set onesignal.app-id and onesignal.rest-api-key.");
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("app_id", appId);
        payload.put("include_player_ids", playerIds);

        Map<String, String> headings = new HashMap<>();
        headings.put("en", title);
        headings.put("tr", title);
        payload.put("headings", headings);

        Map<String, String> contents = new HashMap<>();
        contents.put("en", body);
        contents.put("tr", body);
        payload.put("contents", contents);

        if (data != null && !data.isBlank()) {
            try {
                Object parsed = objectMapper.readValue(data, Object.class);
                payload.put("data", parsed);
            } catch (Exception ex) {
                payload.put("data", Map.of("raw", data));
            }
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + restApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "https://onesignal.com/api/v1/notifications",
                entity,
                String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("OneSignal push failed. Status=" + response.getStatusCode());
        }
    }
}
