package com.juniorscenter.minikadimlar.service.concretes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.juniorscenter.minikadimlar.service.abstracts.PushNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OneSignalPushNotificationServiceImpl implements PushNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(OneSignalPushNotificationServiceImpl.class);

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
        payload.put("include_subscription_ids", playerIds);

        Map<String, String> headings = new HashMap<>();
        headings.put("en", safeText(title, "Minik Adimlar"));
        headings.put("tr", safeText(title, "Minik Adimlar"));
        payload.put("headings", headings);

        Map<String, String> contents = new HashMap<>();
        contents.put("en", safeText(body, "Detaylari uygulamada gorebilirsin."));
        contents.put("tr", safeText(body, "Detaylari uygulamada gorebilirsin."));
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

        ResponseEntity<String> response;
        try {
            response = restTemplate.postForEntity(
                    "https://onesignal.com/api/v1/notifications",
                    entity,
                    String.class
            );
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException(
                    "OneSignal push failed. Status=" + ex.getStatusCode() + ", body=" + ex.getResponseBodyAsString(),
                    ex
            );
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("OneSignal push failed. Status=" + response.getStatusCode() + ", body=" + response.getBody());
        }

        validateDeliveryResponse(response.getBody(), playerIds.size());
    }

    private void validateDeliveryResponse(String responseBody, int requestedRecipientCount) {
        if (responseBody == null || responseBody.isBlank()) {
            logger.warn("OneSignal push returned an empty response for {} requested recipient(s)", requestedRecipientCount);
            return;
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode errors = root.get("errors");
            int recipients = root.path("recipients").asInt(-1);

            if (errors != null && !errors.isEmpty()) {
                throw new IllegalStateException("OneSignal push returned errors: " + errors);
            }

            if (recipients == 0) {
                throw new IllegalStateException("OneSignal push reached 0 recipients. Response=" + responseBody);
            }

            logger.info("OneSignal push accepted. requestedRecipients={}, deliveredRecipients={}", requestedRecipientCount, recipients);
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.warn("Could not parse OneSignal response body: {}", responseBody, ex);
        }
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }
}
