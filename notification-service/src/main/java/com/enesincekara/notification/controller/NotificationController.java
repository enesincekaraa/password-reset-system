package com.enesincekara.notification.controller;

import com.enesincekara.notification.dto.EmailRequest;
import com.enesincekara.notification.dto.ResetEmailRequest;
import com.enesincekara.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }


    @PostMapping("/reset-email")
    public ResponseEntity<Void> sendResetEmail(
            @Valid @RequestBody ResetEmailRequest request) {
        notificationService.sendRestEmail(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/password-changed")
    public ResponseEntity<Void> sendPasswordChangedEmail(
            @Valid @RequestBody EmailRequest request) {
        notificationService.sendPasswordChangedEmail(request);
        return ResponseEntity.ok().build();
    }
}
