package com.juniorscenter.minikadimlar.service.abstracts;

import java.util.List;

public interface PushNotificationService {
    void sendToPlayerIds(List<String> playerIds, String title, String body, String data);
}
