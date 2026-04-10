package com.enesincekara.auth.service;

import com.enesincekara.auth.dto.*;
import com.enesincekara.auth.entity.PasswordResetToken;
import com.enesincekara.auth.entity.User;
import com.enesincekara.auth.exception.EmailAlreadyException;
import com.enesincekara.auth.exception.InvalidTokenException;
import com.enesincekara.auth.exception.PasswordMismatchException;
import com.enesincekara.auth.exception.UserNotFoundException;
import com.enesincekara.auth.repository.PasswordResetTokenRepository;
import com.enesincekara.auth.repository.UserRepository;
import com.enesincekara.auth.security.JwtService;
import com.enesincekara.auth.security.TotpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WebClient.Builder webClientBuilder;
    private final TotpService totpService;

    @Value("${services.notification-service-url}")
    private String notificationServiceUrl;

    @Value("${services.user-service-url}")
    private String userServiceUrl;


    @Transactional
    public MessageResponse register(RegisterRequest req) {

        if (userRepository.existsByEmail(req.getEmail())) {
            throw new EmailAlreadyException("Bu email zaten kayıtlı: " + req.getEmail()
            );
        }

        String hashedPassword= passwordEncoder.encode(req.getPassword());

        User user=new User();
        user.setEmail(req.getEmail());
        user.setPasswordHash(hashedPassword);
        userRepository.save(user);
        log.info("Yeni kullanıcı kayıt oldu : {}",req.getEmail());
        return new MessageResponse("Kayıt başarılı!");
    }

    public AuthResponse login(LoginRequest req) {
        User user =findUserByEmail(req.getEmail());
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw  new UserNotFoundException("Email veya şifre hatalı ");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());

        log.info("Kullanıcı giriş yaptı: {}", user.getEmail());

        return new AuthResponse(token, user.getEmail(), user.getId());
    }


    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest req,String requestIp) {
        User user = findUserByEmail(req.getEmail());

        tokenRepository.invalidateAllByUserId(user.getId());

        String plainToken = UUID.randomUUID().toString().replace("-","")
                + Long.toHexString(new SecureRandom().nextLong());

        String tokenHash = passwordEncoder.encode(plainToken);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(tokenHash);
        resetToken.setUsed(false);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        resetToken.setRequestIp(requestIp);
        tokenRepository.save(resetToken);

        sendResetEmail(user.getEmail(),plainToken);
        log.info("Şifre sıfırlama maili gmnderildi: {}", user.getEmail());
        log.info("TEST TOKEN: {}", plainToken);
        return new MessageResponse("Şifre sıfırlama linki email adresinize gönderildi");

    }


    @Transactional
    public MessageResponse resetPassword(
            ResetPasswordWithTotpRequest req,
            String requestIp) {

        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new PasswordMismatchException("Şifreler eşleşmiyor");
        }

        List<PasswordResetToken> activeTokens =
                tokenRepository.findAllActiveTokens(LocalDateTime.now());

        PasswordResetToken matched = activeTokens.stream()
                .filter(t -> passwordEncoder.matches(req.getToken(), t.getTokenHash()))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidTokenException("Geçersiz veya süresi dolmuş link")
                );

        /*
         * IP kontrolü.
         * Farklı IP'den geliyorsa 2 seçenek:
         *
         * 1. Kullanıcının 2FA'sı aktifse → TOTP kodu iste
         * 2. Kullanıcının 2FA'sı yoksa   → direkt reddet
         *    (güvenlik için 2FA kurması gerekiyor)
         */
        if (!matched.getRequestIp().equals(requestIp)){
            log.warn("Farklı IP! original={}, current={}",
                    matched.getRequestIp(), requestIp);

            User user = matched.getUser();

            // 2FA aktif değilse reddet
            if (!user.isTotpEnabled()) {
                throw new InvalidTokenException(
                        "Güvenlik nedeniyle bu işlem reddedildi. " +
                                "Lütfen 2FA kurun veya aynı ağdan tekrar deneyin."
                );
            }

            // 2FA aktifse kod geldi mi?
            if (req.getTotpCode() == null || req.getTotpCode().isBlank()) {
                throw new InvalidTokenException(
                        "Farklı IP tespit edildi. " +
                                "Google Authenticator kodunuzu girin."
                );
            }

            // Kod doğru mu?
            if (!totpService.verifyCode(user.getTotpSecret(), req.getTotpCode())) {
                throw new InvalidTokenException("Geçersiz Google Authenticator kodu");
            }

            log.info("Farklı IP doğrulandı TOTP ile: {}", user.getEmail());
        }

        // user-service'e sor — şifre geçmişte var mı?
        updatePasswordOnUserService(
                matched.getUser().getId(),
                req.getNewPassword()
        );

        // auth-service şifresini güncelle
        matched.setUsed(true);
        tokenRepository.save(matched);

        String newHash = passwordEncoder.encode(req.getNewPassword());
        matched.getUser().setPasswordHash(newHash);
        userRepository.save(matched.getUser());

        sendPasswordChangedEmail(matched.getUser().getEmail());

        log.info("Şifre güncellendi: {}", matched.getUser().getEmail());

        return new MessageResponse("Şifreniz başarıyla güncellendi");
    }

    /*
     * 2FA kurulum.
     * 1. Secret key üret
     * 2. DB'ye kaydet
     * 3. QR kodu döndür
     */
    @Transactional
    public SetupTotpResponse setupTotp(String email) {
        User user = findUserByEmail(email);

        String secret = totpService.generateSecret();
        user.setTotpSecret(secret);
        userRepository.save(user);


        String qrCodeUri = totpService.generateQrCodeUri(secret,email);

        log.info("2FA kurulumu başlatıldı: {}", email);
        return  new SetupTotpResponse(qrCodeUri,secret);
    }

    /*
     * 2FA aktive et.
     * Kullanıcı QR kodu okuduktan sonra
     * Google Authenticator'dan gelen kodu girer.
     * Kod doğruysa totp_enabled = true yapılır.
     */
    @Transactional
    public MessageResponse activateTotp(VerifyTotpRequest req){
        User user = findUserByEmail(req.getEmail());
        if (user.getTotpSecret() == null){
            throw new RuntimeException("Önce 2FA kurulumunu başlatın");
        }
        if (!totpService.verifyCode(user.getTotpSecret(), req.getCode())){
            throw new RuntimeException("Geçersiz kod");
        }

        user.setTotpEnabled(true);
        userRepository.save(user);
        log.info("2FA aktive edildi: {}", req.getEmail());
        return new MessageResponse("2FA başarıyla aktive edildi!");

    }
    private void sendResetEmail(String email, String token) {
        try {
            webClientBuilder.build()
                    .post()
                    .uri(notificationServiceUrl + "/api/notifications/reset-email")
                    .bodyValue(new ResetEmailRequest(email,token))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        }catch (Exception e){
            log.error("Mail gönderilemedi: {}", e.getMessage());
        }
    }

    private void sendPasswordChangedEmail(String email) {
        try {
            webClientBuilder.build()
                    .post()
                    .uri(notificationServiceUrl + "/api/notifications/password-changed")
                    .bodyValue(new EmailRequest(email))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            log.error("Bilgilendirme maili gönderilemedi: {}", e.getMessage());
        }
    }

    private void updatePasswordOnUserService(Long userId,String newPassword) {
        try {
            webClientBuilder.build()
                    .put()
                    .uri(userServiceUrl + "/api/users/password")
                    .bodyValue(new UpdatePasswordRequest(userId,newPassword))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        }catch (Exception e) {
            log.error("Şifre güncellenemedi: {}", e.getMessage());
            throw new RuntimeException("Şifre güncellenirken hata oluştu");
        }
    }

    private User findUserByEmail(String email) {
       return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("Bu email ile kayıtlı kullanıcı yok")
                );
    }

}
