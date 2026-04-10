package com.enesincekara.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ResetPasswordRequest {
    @NotBlank(message = "Token boş olamaz")
    private String token;
    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 8, max = 50, message = "Şifre 8-50 karakter olmalı")
    private String newPassword;
    @NotBlank(message = "Şifre tekrarı boş olamaz")
    private String confirmPassword;


}
