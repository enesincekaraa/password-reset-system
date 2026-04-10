package com.enesincekara.auth.controller;

import com.enesincekara.auth.dto.*;
import com.enesincekara.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest) {

        String ip = httpRequest.getRemoteAddr();
        return ResponseEntity.ok(authService.forgotPassword(request, ip));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordWithTotpRequest request,
            HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        return ResponseEntity.ok(authService.resetPassword(request, ip));
    }

    /*
     * 2FA kurulum başlat.
     * QR kodu ve secret key döner.
     * Kullanıcı QR'ı Google Authenticator ile okur.
     */
    @PostMapping("/2fa/setup")
    public ResponseEntity<SetupTotpResponse> setupTotp(
            @RequestParam String email) {
        return ResponseEntity.ok(authService.setupTotp(email));
    }

    /*
     * 2FA aktive et.
     * Kullanıcı QR'ı okuduktan sonra
     * Google Authenticator'dan gelen kodu girer.
     * Kod doğruysa 2FA aktive olur.
     */
    @PostMapping("/2fa/activate")
    public ResponseEntity<MessageResponse> activateTotp(
            @Valid @RequestBody VerifyTotpRequest request) {
        return ResponseEntity.ok(authService.activateTotp(request));
    }

}
