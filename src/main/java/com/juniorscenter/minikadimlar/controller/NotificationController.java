package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.NotificationService;
import com.juniorscenter.minikadimlar.service.dtos.requests.notification.RegisterDeviceTokenRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.DeviceTokenResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/device-tokens/register")
    public ResponseEntity<DeviceTokenResponse> registerDeviceToken(@RequestBody @Valid RegisterDeviceTokenRequest request) {
        DeviceTokenResponse response = notificationService.registerDeviceToken(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/notifications")
    public ResponseEntity<NotificationListResponse> getNotifications(
            @RequestParam(required = false, defaultValue = "false") boolean unreadOnly
    ) {
        NotificationListResponse response = notificationService.getNotifications(unreadOnly);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {
        NotificationResponse response = notificationService.markAsRead(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
