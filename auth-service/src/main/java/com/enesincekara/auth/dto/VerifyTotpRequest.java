package com.enesincekara.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class VerifyTotpRequest {

    /*
     * Hangi kullanıcının 2FA'sını doğruluyoruz?
     */
    @NotBlank(message = "Email boş olamaz")
    private String email;

    /*
     * Google Authenticator'dan görülen 6 haneli kod.
     * Örnek: "483921"
     */
    @NotBlank(message = "Kod boş olamaz")
    @Size(min = 6, max = 6, message = "Kod 6 haneli olmalı")
    private String code;
}