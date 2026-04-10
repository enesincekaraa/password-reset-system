package com.enesincekara.user.controller;

import com.enesincekara.user.dto.MessageResponse;
import com.enesincekara.user.dto.UpdatePasswordRequest;
import com.enesincekara.user.services.PasswordHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")

public class PasswordHistoryController {
    private final PasswordHistoryService passwordHistoryService;

    public PasswordHistoryController(PasswordHistoryService passwordHistoryService) {
        this.passwordHistoryService = passwordHistoryService;
    }

    @PutMapping("/password")
    public ResponseEntity<MessageResponse> updatePassword(
            @Valid @RequestBody UpdatePasswordRequest request) {
        return ResponseEntity.ok(
                passwordHistoryService.updatePassword(request)
        );
    }
}
