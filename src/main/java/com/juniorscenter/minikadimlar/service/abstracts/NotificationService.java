package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.notification.RegisterDeviceTokenRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.DeviceTokenResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationResponse;
import org.springframework.stereotype.Service;

@Service
public interface NotificationService {
    DeviceTokenResponse registerDeviceToken(RegisterDeviceTokenRequest request);

    NotificationListResponse getNotifications(boolean unreadOnly);

    NotificationResponse markAsRead(Long notificationId);
}
