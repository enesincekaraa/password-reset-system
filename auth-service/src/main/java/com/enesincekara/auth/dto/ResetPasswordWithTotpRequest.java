package com.enesincekara.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ResetPasswordWithTotpRequest {

    /*
     * Maildeki token
     */
    @NotBlank(message = "Token boş olamaz")
    private String token;

    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 8, max = 50)
    private String newPassword;

    @NotBlank(message = "Şifre tekrarı boş olamaz")
    private String confirmPassword;

    /*
     * IP farklıysa bu alan zorunlu.
     * IP aynıysa null olabilir.
     * Google Authenticator'dan alınan 6 haneli kod.
     */
    private String totpCode;
}